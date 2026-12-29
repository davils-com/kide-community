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

import com.davils.kide.engine.core.fixture.fileOrNull
import com.davils.kide.engine.core.fixture.project.withFiles
import com.davils.kore.kheck.Logger
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File

private const val AGAIN: String = "Again"
private const val LIST: String = "projects.yaml"

private const val FIFTY: Int = 50
private const val NEWER: String = "\$version: 9"
private const val BROKEN: String = "projects: ["

private suspend fun recentIn(root: File, block: suspend (RecentProjectService) -> Unit) {
    withFiles(root) { files, scope ->
        val store = RecentProjectStore.opened(files = files, scope = scope, log = ProjectLog(Logger.None))
        block(RecentProjectService(store))
    }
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
            val aside = beside.filter { file -> "corrupt" in file.name }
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
