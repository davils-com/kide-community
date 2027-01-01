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

package com.davils.kide.engine.core.data.service.window

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kide.engine.core.data.service.project.ProjectStates
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.fixture.project.withFiles
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kore.kheck.Logger
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CoroutineScope

private const val FIRST: String = "first"
private const val SECOND: String = "second"
private const val EMPTY: String = "start: { width: 0, height: 700 }"
private const val HALF: String = "start: { width: 900 }"
private const val DAMAGED: String = "start: ["
private const val NEWER: String = "\$version: 9"
private val SHARED: Path = Path.parse("state://windows.yaml")
private val wide: WindowGeometry = WindowGeometry(x = 40, y = 60, width = 1_600, height = 900)
private val tall: WindowGeometry = WindowGeometry(x = 0, y = 0, width = 1_300, height = 1_100)
private val filling: WindowGeometry = tall.copy(mode = WindowMode.Maximized)

private fun WindowGeometry.atOrigin(): WindowGeometry = copy(x = 0, y = 0)

private suspend fun FileSystem.write(path: Path, text: String) {
    val written = writeText(path, text)
    val _ = written.getOrThrow()
}

private fun sizesOf(
    files: FileSystem,
    scope: CoroutineScope,
    faults: StateFaults = StateFaults(Logger.None),
): WindowSizes = WindowSizes(files = files, scope = scope, faults = faults)

private fun StateFaults.kinds(): List<FileFault> = all.value.map { record -> record.fault }

class WindowSizesTest : FunSpec({
    context("the size of a window") {
        test("comes back after a restart, without the place on the screen") {
            val state = tempdir()
            withFiles(state) { files, scope ->
                val sizes = sizesOf(files, scope)
                sizes.start.load() shouldBe null
                sizes.start.save(wide)
                sizes.of(FIRST).save(filling)
            }
            withFiles(state) { files, scope ->
                val sizes = sizesOf(files, scope)
                sizes.start.load() shouldBe wide.atOrigin()
                sizes.of(FIRST).load() shouldBe filling
                files.readText(SHARED).getOrThrow() shouldNotContain "x:"
            }
        }

        test("is its own for every project, and a new project starts with the last one") {
            withFiles(tempdir()) { files, scope ->
                val sizes = sizesOf(files, scope)
                sizes.of(FIRST).save(wide)
                sizes.of(SECOND).load() shouldBe wide.atOrigin()
                sizes.of(SECOND).save(tall)
                sizes.of(FIRST).load() shouldBe wide.atOrigin()
                sizes.of("third").load() shouldBe tall
                sizes.start.load() shouldBe null
            }
        }

        test("leaves with the rest of what is kept for a project") {
            withFiles(tempdir()) { files, scope ->
                val states = ProjectStates(files)
                val sizes = sizesOf(files, scope)
                sizes.of(FIRST).save(wide)
                states.drop(FIRST)
                files.exists(states.placeOf(FIRST)).getOrNull() shouldBe false
            }
        }
    }

    context("a size that cannot be used") {
        test("is the usual one when the file is damaged or holds nonsense") {
            withFiles(tempdir()) { files, scope ->
                val sizes = sizesOf(files, scope)
                files.write(SHARED, DAMAGED)
                sizes.start.load() shouldBe null
                files.write(SHARED, EMPTY)
                sizes.start.load() shouldBe null
                files.write(SHARED, HALF)
                sizes.start.load() shouldBe null
            }
        }

        test("puts a damaged file aside, tells it once and keeps sizes again") {
            withFiles(tempdir()) { files, scope ->
                val faults = StateFaults(Logger.None)
                val sizes = sizesOf(files, scope, faults)
                files.write(SHARED, DAMAGED)
                repeat(2) { sizes.start.load() shouldBe null }
                files.readText(Path.parse("state://windows.refused.yaml")).getOrThrow() shouldBe DAMAGED
                faults.all.value shouldBe setOf(FileFaultRecord(file = "$SHARED", fault = FileFault.Refused))
                sizes.start.save(wide)
                sizes.start.load() shouldBe wide.atOrigin()
            }
        }

        test("reads the file of a newer Kide and never changes it") {
            withFiles(tempdir()) { files, scope ->
                val faults = StateFaults(Logger.None)
                val sizes = sizesOf(files, scope, faults)
                listOf(NEWER, "$NEWER\nstart: unknown").forEach { newer ->
                    files.write(SHARED, newer)
                    sizes.start.save(tall)
                    val _ = sizes.start.load()
                    files.readText(SHARED).getOrThrow() shouldBe newer
                }
                files.write(SHARED, "$NEWER\nstart: { width: 900, height: 700, isPinned: true }")
                sizes.start.load() shouldBe WindowGeometry(x = 0, y = 0, width = 900, height = 700)
                faults.kinds() shouldBe listOf(FileFault.Newer)
            }
        }

        test("is reported when it cannot be written") {
            withFiles(tempdir()) { files, scope ->
                val blocked = files.createDirectory(SHARED)
                val _ = blocked.getOrThrow()
                shouldThrow<IllegalStateException> { sizesOf(files, scope).start.save(wide) }
            }
        }
    }
})
