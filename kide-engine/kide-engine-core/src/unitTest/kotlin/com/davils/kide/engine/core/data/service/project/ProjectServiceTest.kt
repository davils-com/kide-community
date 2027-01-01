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

import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.data.dto.project.NewProjectRecord
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.data.dto.project.ProjectRecord
import com.davils.kide.engine.core.fixture.project.projectsIn
import com.davils.kide.engine.core.fixture.project.projectsOf
import com.davils.kide.engine.core.fixture.project.tree
import com.davils.kide.engine.core.fixture.project.withFiles
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.io.File
import java.nio.file.Files
import kotlin.time.Duration.Companion.seconds

private const val NAME: String = "Nori"
private const val EMPTY: String = "empty"
private const val WORK: String = "work"
private const val A_FILE: String = "a.txt"
private const val NEW_FILE: String = "new.txt"
private const val PLAIN: String = "plain"
private const val FULL: String = "full"
private const val TAKEN: String = "taken"
private const val VERSION: String = "\$version: 1"
private const val LONG_NAME: Int = 300
private const val LARGE_FILE: Int = 70_000
private const val DIRECTORY: String = ".kide"
private const val FILE: String = ".kide/project.yaml"

private fun newIn(location: File, name: String = NAME, template: String? = null): NewProjectRecord =
    NewProjectRecord(name = name, location = location.path, template = template)

private fun yaml(vararg lines: String): String = lines.joinToString(separator = "\n", postfix = "\n")

private fun File.names(): List<String> {
    val found = list().orEmpty()
    return found.toList()
}

private suspend fun ProjectService.opened(place: File): ProjectRecord {
    val opened = open(place.path)
    return opened.getOrNull().shouldNotBeNull()
}

private suspend fun ProjectService.faultOf(project: NewProjectRecord): ProjectFault? {
    val plan = plan(project)
    return plan.fault
}

private fun File.withProjectFile(text: String): File {
    resolve(DIRECTORY).mkdirs()
    resolve(FILE).writeText(text)
    return this
}

private fun ProjectService.missing(): Map<String, Boolean> =
    records.current().associate { record -> record.name to record.isMissing }

class ProjectServiceTest : FunSpec({
    context("a new project") {
        test("holds only what can be checked in, and is open afterwards") {
            val work = tempdir()
            projectsIn(tempdir()) { projects ->
                val created = projects.create(newIn(work.resolve("a/b"))).getOrNull()
                created.shouldNotBeNull().name shouldBe NAME
                val tree = work.resolve("a/b/$NAME").tree()
                tree.keys shouldBe setOf(FILE)
                val text = tree.getValue(FILE)
                val lines = text.lines().filter { line -> line.isNotBlank() }
                lines shouldBe listOf(VERSION, "name: $NAME")
                text shouldNotContain work.path
                text shouldNotContain "\r"
                projects.records.current() shouldBe listOf(created)
                work.resolve("a/b").names() shouldBe listOf(NAME)
            }
        }

        test("takes an empty directory and never one with files") {
            val work = tempdir()
            work.resolve(EMPTY).mkdir() shouldBe true
            work.resolve(FULL).mkdir() shouldBe true
            work.resolve("full/kept.txt").writeText("kept")
            projectsIn(tempdir()) { projects ->
                val created = projects.create(newIn(work, name = EMPTY))
                created.failureOrNull() shouldBe null
                projects.create(newIn(work, name = FULL)) shouldBe Outcome.Failure(ProjectFault.Occupied)
                work.resolve(FULL).tree() shouldBe mapOf("kept.txt" to "kept")
            }
        }

        test("leaves nothing behind when it fails") {
            val work = tempdir()
            val state = tempdir()
            projectsIn(state) { projects ->
                val failed = projects.create(newIn(work.resolve("new/place"), template = "absent"))
                failed.failureOrNull() shouldBe ProjectFault.TemplateFailed
                work.names() shouldBe emptyList()
                projects.records.current() shouldBe emptyList()
            }
        }

        test("is checked while the user types") {
            val work = tempdir()
            work.resolve(TAKEN).writeText("a file")
            projectsIn(tempdir()) { projects ->
                val good = projects.plan(newIn(work, name = " $NAME "))
                good.path shouldBe work.resolve(NAME).path
                good.fault shouldBe null
                projects.faultOf(newIn(work, name = " ")) shouldBe ProjectFault.NoName
                projects.faultOf(newIn(work, name = "a/b")) shouldBe ProjectFault.BadName
                projects.faultOf(newIn(work, name = "NUL")) shouldBe ProjectFault.BadName
                projects.faultOf(newIn(work, name = TAKEN)) shouldBe ProjectFault.Occupied
                projects.faultOf(newIn(File("relative"))) shouldBe ProjectFault.BadLocation
                projects.faultOf(newIn(work.resolve(TAKEN))) shouldBe ProjectFault.NotWritable
            }
        }
    }

    context("a directory") {
        test("is opened without a change and named after itself") {
            val work = tempdir().resolve(PLAIN)
            work.mkdir() shouldBe true
            work.resolve(A_FILE).writeText("a")
            projectsIn(tempdir()) { projects ->
                val opened = projects.opened(work)
                opened.name shouldBe PLAIN
                projects.close(opened.key)
                projects.records.current() shouldBe emptyList()
                work.tree() shouldBe mapOf(A_FILE to "a")
            }
        }

        test("is the same project through a link, and is open once") {
            val root = tempdir()
            val work = root.resolve(WORK)
            work.mkdir() shouldBe true
            val link = Files.createSymbolicLink(root.toPath().resolve("link"), work.toPath())
            projectsIn(tempdir()) { projects ->
                val first = projects.opened(work)
                val second = projects.opened(link.toFile())
                second shouldBe first
                projects.open.value.size shouldBe 1
            }
        }

        test("has to be there and to be a directory") {
            val work = tempdir()
            work.resolve("file").writeText("a file")
            projectsIn(tempdir()) { projects ->
                listOf("gone", "file").forEach { name ->
                    projects.open(work.resolve(name).path) shouldBe Outcome.Failure(ProjectFault.Missing)
                }
                projects.open("relative") shouldBe Outcome.Failure(ProjectFault.Missing)
            }
        }
    }

    context("the directory of an open project") {
        test("is missed once it is gone, alone, and found once it is back") {
            val root = tempdir()
            val places = listOf("a", "b").map { name -> root.resolve(name).also(File::mkdir) }
            projectsIn(tempdir()) { projects ->
                places.forEach { place -> projects.opened(place) }
                val aside = root.resolve("aside")
                places.first().renameTo(aside) shouldBe true
                projects.check()
                projects.missing() shouldBe mapOf("a" to true, "b" to false)
                aside.renameTo(places.first()) shouldBe true
                projects.check()
                projects.missing() shouldBe mapOf("a" to false, "b" to false)
            }
        }

        test("is taken anew when another one lies in its place") {
            val work = tempdir().resolve(WORK)
            work.mkdir() shouldBe true
            withFiles(tempdir()) { files, scope ->
                val projects = projectsOf(files, scope)
                val opened = projects.opened(work)
                work.deleteRecursively() shouldBe true
                projects.check()
                projects.missing() shouldBe mapOf(WORK to true)
                work.mkdir() shouldBe true
                work.resolve(NEW_FILE).writeText("new")
                files.readText(opened.root.child(NEW_FILE)).getOrNull() shouldBe null
                projects.check()
                projects.records.current() shouldBe listOf(opened)
                files.readText(opened.root.child(NEW_FILE)).getOrNull() shouldBe "new"
            }
        }

        test("is taken anew when it was replaced between two looks") {
            val work = tempdir().resolve(WORK)
            work.mkdir() shouldBe true
            withFiles(tempdir()) { files, scope ->
                val projects = projectsOf(files, scope)
                val opened = projects.opened(work)
                work.renameTo(work.resolveSibling("old")) shouldBe true
                work.mkdir() shouldBe true
                work.resolve(NEW_FILE).writeText("new")
                projects.check()
                projects.records.current() shouldBe listOf(opened)
                files.readText(opened.root.child(NEW_FILE)).getOrNull() shouldBe "new"
            }
        }

        test("is not created by Kide, and the project can still be closed") {
            val work = tempdir().resolve(WORK)
            work.mkdir() shouldBe true
            withFiles(tempdir()) { files, scope ->
                val projects = projectsOf(files, scope)
                val opened = projects.opened(work)
                work.deleteRecursively() shouldBe true
                val _ = files.writeText(opened.root.child(A_FILE), "a")
                projects.check()
                work.exists() shouldBe false
                projects.close(opened.key)
                projects.check()
                projects.records.current() shouldBe emptyList()
            }
        }

        test("is looked for on its own while a project is open") {
            val work = tempdir().resolve(WORK)
            work.mkdir() shouldBe true
            withFiles(tempdir()) { files, scope ->
                val projects = projectsOf(files, scope)
                val following = scope.launch { projects.follow() }
                val _ = projects.opened(work)
                work.deleteRecursively() shouldBe true
                val _ = withTimeout(20.seconds) {
                    projects.records.changes.first { records -> records.any(ProjectRecord::isMissing) }
                }
                following.cancel()
            }
        }
    }

    context("the file of a project somebody else wrote") {
        test("gives the project its name") {
            val work = tempdir().withProjectFile(yaml(VERSION, "name: Kasse"))
            projectsIn(tempdir()) { projects -> projects.opened(work).name shouldBe "Kasse" }
        }

        test("is refused and stays as it is when it is broken, too new, too large or hides something") {
            val texts = mapOf(
                "name: [" to ProjectFault.Unreadable,
                yaml(VERSION, "name: ' '") to ProjectFault.Unreadable,
                yaml(VERSION, """name: "a\u202eb"""") to ProjectFault.Unreadable,
                yaml(VERSION, """name: "a\u0007b"""") to ProjectFault.Unreadable,
                yaml(VERSION, "name: ${"x".repeat(LONG_NAME)}") to ProjectFault.Unreadable,
                yaml(VERSION, "# ${"x".repeat(LARGE_FILE)}", "name: a") to ProjectFault.Unreadable,
                yaml("\$version: 9", "name: a") to ProjectFault.TooNew,
            )
            projectsIn(tempdir()) { projects ->
                texts.forEach { [text, fault] ->
                    val work = tempdir().withProjectFile(text)
                    projects.open(work.path) shouldBe Outcome.Failure(fault)
                    work.tree() shouldBe mapOf(FILE to text)
                }
                projects.records.current() shouldBe emptyList()
            }
        }

        test("is not read when it leads out of the project") {
            val outside = tempdir().withProjectFile(yaml(VERSION, "name: Outside"))
            val work = tempdir()
            val _ = Files.createSymbolicLink(work.resolve(DIRECTORY).toPath(), outside.resolve(DIRECTORY).toPath())
            projectsIn(tempdir()) { projects -> projects.open(work.path).getOrNull()?.name shouldBe null }
        }
    }

    context("the plugins") {
        test("learn where an open project lies") {
            val work = tempdir().resolve(PLAIN)
            work.mkdir() shouldBe true
            projectsIn(tempdir()) { projects ->
                val key = projects.opened(work).key
                val [project] = projects.open.value
                File(projects.folderOf(project).shouldNotBeNull()).canonicalFile shouldBe work.canonicalFile
                projects.close(key)
                projects.folderOf(project) shouldBe null
            }
        }

        test("see the open projects and the one the user works in") {
            val root = tempdir()
            val places = listOf("a", "b").map { name -> root.resolve(name).also(File::mkdir) }
            projectsIn(tempdir()) { projects ->
                val keys = places.map { place -> projects.opened(place).key }
                projects.open.value.map { project -> project.name } shouldBe listOf("a", "b")
                projects.focused.value shouldBe null
                projects.focus(keys.first())
                projects.focused.value?.name shouldBe "a"
                projects.focus("unknown")
                projects.focused.value?.name shouldBe "a"
                projects.close(keys.first())
                projects.focused.value shouldBe null
                projects.close(keys.first())
                projects.open.value.map { project -> project.name } shouldBe listOf("b")
            }
        }
    }
})
