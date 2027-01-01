/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kide.engine.core.data.service.project

import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.fixture.fileOrNull
import com.davils.kide.engine.core.fixture.project.projectsOf
import com.davils.kide.engine.core.fixture.project.tree
import com.davils.kide.engine.core.fixture.project.withFiles
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.kheck.Logger
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File

private const val AGAIN: String = "Again"
private const val LIST: String = "projects.yaml"

private const val SECRET: String = "/work/secret"
private const val STATES: String = "state/projects"
private const val HISTORY: String = "$STATES/recent/projects"
private const val FIFTY: Int = 50
private const val NEWER: String = "\$version: 9"
private const val BROKEN: String = "projects: ["

private suspend fun recentIn(root: File, block: suspend (RecentProjectService) -> Unit) {
    withFiles(root) { files, scope ->
        val store = RecentProjectStore.opened(files = files, scope = scope, faults = StateFaults(Logger.None))
        block(RecentProjectService(store = store, states = ProjectStates(files)))
    }
}

private fun File.naming(text: String): List<String> {
    val found = tree().filterValues { content -> text in content }
    return found.keys.toList()
}

private fun RecentProjectService.names(): List<String> {
    val shelf = records.current()
    return shelf.projects.map { project -> project.name }
}

class RecentProjectServiceTest : FunSpec({
    context("the last projects") {
        test("stay for the next start, the newest first and each once") {
            val root = tempdir()
            recentIn(root) { recent ->
                recent.records.current().location shouldBe File(System.getProperty("user.home"), "Projects").path
                listOf("/a" to "A", "/b" to "B", "/a" to AGAIN).forEach { [path, name] -> recent.put(path, name) }
                recent.names() shouldBe listOf(AGAIN, "B")
                recent.settle("/work")
            }
            recentIn(root) { recent ->
                recent.names() shouldBe listOf(AGAIN, "B")
                recent.records.current().location shouldBe "/work"
                recent.remove("/a")
                recent.names() shouldBe listOf("B")
            }
        }

        test("leave nothing of a project behind when it is taken off the list") {
            val root = tempdir()
            recentIn(root) { recent ->
                recent.put(path = SECRET, name = "Secret")
                recent.put(path = "/b", name = "B")
                recent.remove(SECRET)
                recent.names() shouldBe listOf("B")
                root.naming(SECRET) shouldBe emptyList()
            }
        }

        test("lose the texts an earlier Kide kept of them") {
            val root = tempdir()
            recentIn(root) { recent -> recent.put(path = "/b", name = "B") }
            val history = root.resolve(HISTORY)
            val old = history.resolve("blobs/1-old")
            listOf(old, history.resolve("manifest")).forEach { file ->
                file.parentFile.mkdirs()
                file.writeText(SECRET)
            }
            recentIn(root) { recent -> recent.names() shouldBe listOf("B") }
            root.naming(SECRET) shouldBe emptyList()
        }

        test("take what Kide kept for a project with them, and nothing of the project itself") {
            val root = tempdir()
            val work = tempdir().resolve("work")
            work.mkdir() shouldBe true
            work.resolve("a.txt").writeText("a")
            withFiles(root) { files, scope ->
                val opening = projectsOf(files, scope).open(work.path)
                val opened = opening.getOrNull().shouldNotBeNull()
                val states = ProjectStates(files)
                val store = RecentProjectStore.opened(files = files, scope = scope, faults = StateFaults(Logger.None))
                val recent = RecentProjectService(store = store, states = states)
                recent.put(path = opened.path, name = opened.name)
                root.resolve("$STATES/${opened.key}").exists() shouldBe true
                recent.remove(opened.path)
                root.resolve("$STATES/${opened.key}").exists() shouldBe false
                work.tree() shouldBe mapOf("a.txt" to "a")
            }
        }

        test("are at most fifty") {
            recentIn(tempdir()) { recent ->
                repeat(FIFTY + 2) { number -> recent.put(path = "/$number", name = "$number") }
                recent.names() shouldHaveSize FIFTY
                recent.names().first() shouldBe "${FIFTY + 1}"
            }
        }

        test("say which directory is gone, and that it is back") {
            val work = tempdir()
            val place = work.resolve("nori")
            recentIn(tempdir()) { recent ->
                recent.put(path = place.path, name = "Nori")
                recent.records.current().missing shouldBe emptySet()
                recent.refresh()
                recent.records.current().missing shouldBe setOf(place.path)
                place.mkdir() shouldBe true
                recent.refresh()
                recent.records.current().missing shouldBe emptySet()
            }
        }

        test("begin anew when the list is broken, which is put aside") {
            val root = tempdir()
            recentIn(root) { recent -> recent.put(path = "/a", name = "A") }
            val list = root.fileOrNull(LIST).shouldNotBeNull()
            list.writeText(BROKEN)
            recentIn(root) { recent ->
                recent.names() shouldBe emptyList()
                recent.put(path = "/b", name = "B")
                recent.names() shouldBe listOf("B")
            }
            val beside = list.parentFile.listFiles().orEmpty()
            val aside = beside.filter { file -> "refused" in file.name }
            aside.map(File::readText) shouldBe listOf(BROKEN)
        }

        test("are kept until the end when their list was written by a newer Kide, which stays as it is") {
            val root = tempdir()
            recentIn(root) { recent -> recent.put(path = "/a", name = "A") }
            val list = root.fileOrNull(LIST).shouldNotBeNull()
            list.writeText("$NEWER\nprojects: []\n")
            recentIn(root) { recent ->
                recent.put(path = "/b", name = "B")
                recent.names() shouldBe listOf("B")
            }
            list.readText() shouldBe "$NEWER\nprojects: []\n"
        }
    }
})
