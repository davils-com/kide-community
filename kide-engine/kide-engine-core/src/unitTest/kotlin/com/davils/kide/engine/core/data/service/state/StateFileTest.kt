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

package com.davils.kide.engine.core.data.service.state

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.service.project.menuConfiguration
import com.davils.kide.engine.core.fixture.project.withFiles
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope

private const val OPEN: String = "isOpen: false"

private const val SHUT: String = "isOpen: true"

private const val NAME: String = "menu.yaml"

private const val OLDER: String = "older.yaml"

private val ROOT: Path = Path.parse("state://now")

private val FORMER: Path = Path.parse("state://before")

private val FILE: Path = ROOT.child(NAME)

private suspend fun FileSystem.put(path: Path, text: String) {
    path.parent?.let { directory -> val _ = createDirectory(directory) }
    val written = writeText(path, text)
    val _ = written.getOrThrow()
}

private suspend fun FileSystem.isThere(path: Path): Boolean = exists(path).getOrThrow()

private fun fileOf(
    files: FileSystem,
    scope: CoroutineScope,
    faults: MutableList<FileFaultRecord> = mutableListOf(),
): StateFile<MenuShapeRecord> = StateFile(
    definition = menuConfiguration,
    files = files,
    scope = scope,
    formerIds = listOf("oldest", "older"),
    onFault = faults::add,
)

class StateFileTest : FunSpec({
    context("a file with another name or another folder than before") {
        test("is taken along from the newest place it had") {
            listOf(ROOT.child(OLDER), ROOT.child("oldest.yaml"), FORMER.child(NAME)).forEach { before ->
                withFiles(tempdir()) { files, scope ->
                    val faults = mutableListOf<FileFaultRecord>()
                    files.put(path = before, text = OPEN)
                    fileOf(files, scope, faults).read(StatePlace(root = ROOT, former = listOf(FORMER)))
                    files.readText(FILE).getOrThrow() shouldBe OPEN
                    files.isThere(before) shouldBe false
                    faults.shouldBeEmpty()
                }
            }
        }

        test("stays where it is when there is one in the new place already") {
            withFiles(tempdir()) { files, scope ->
                files.put(path = FILE, text = SHUT)
                files.put(path = ROOT.child(OLDER), text = OPEN)
                fileOf(files, scope).read(StatePlace(ROOT))
                files.readText(FILE).getOrThrow() shouldBe SHUT
                files.isThere(ROOT.child(OLDER)) shouldBe true
            }
        }

        test("is told and not replaced when it cannot be moved") {
            withFiles(tempdir()) { files, scope ->
                val faults = mutableListOf<FileFaultRecord>()
                files.put(path = Path.parse("state://now"), text = SHUT)
                files.put(path = FORMER.child(NAME), text = OPEN)
                val file = fileOf(files, scope, faults)
                val place = StatePlace(root = ROOT, work = FORMER, former = listOf(FORMER))
                file.update(place) { shape -> shape } shouldBe false
                files.readText(FORMER.child(NAME)).getOrThrow() shouldBe OPEN
                faults shouldBe listOf(FileFaultRecord(file = "$FILE", fault = FileFault.Unread))
            }
        }
    }
})
