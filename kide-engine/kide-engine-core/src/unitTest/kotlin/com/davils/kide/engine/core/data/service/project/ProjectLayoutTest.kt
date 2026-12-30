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

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readText
import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kide.engine.core.fixture.project.withFiles
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.TestConfiguration
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

private const val KEY: String = "nori"
private const val FIRST: String = "first"
private const val SECOND: String = "second"

private suspend fun TestConfiguration.kept(
    block: suspend (files: FileSystem, place: Path, faults: MutableList<LayoutFault?>) -> Unit,
) {
    withFiles(tempdir()) { files, _ -> block(files, ProjectStates(files).placeOf(KEY), mutableListOf()) }
}

class ProjectLayoutTest : FunSpec({
    context("the layout of a project") {
        test("is nothing at first, and comes back as it was kept last") {
            kept { files, place, faults ->
                val layout = ProjectLayout(files = files, directory = place, onFault = faults::add)
                layout.load() shouldBe null
                listOf(FIRST, SECOND).forEach { text -> layout.save(text) }
                ProjectLayout(files = files, directory = place, onFault = faults::add).load() shouldBe SECOND
                faults shouldBe emptyList()
            }
        }

        test("is put aside when it is refused, so that nothing of it is lost") {
            kept { files, place, faults ->
                val layout = ProjectLayout(files = files, directory = place, onFault = faults::add)
                layout.save(FIRST)
                layout.refused(text = FIRST, refusal = SnapshotRefusal.Malformed)
                files.readText(place.child("workspace.refused")).getOrThrow() shouldBe FIRST
                files.exists(place.child("workspace.layout")).getOrNull() shouldBe false
                faults shouldBe listOf(LayoutFault.Refused)
            }
        }
    }

    context("a layout the disk does not take") {
        test("is told once, and once more when it works again") {
            kept { files, place, faults ->
                val blocked = place.child("workspace.layout")
                val layout = ProjectLayout(files = files, directory = place, onFault = faults::add)
                val _ = files.createDirectory(blocked).getOrThrow()
                repeat(2) { val _ = shouldThrow<Exception> { layout.save(FIRST) } }
                val _ = shouldThrow<Exception> { layout.load() }
                faults shouldBe listOf(LayoutFault.Unsaved, LayoutFault.Unread)
                files.delete(blocked).getOrThrow()
                layout.save(FIRST)
                faults.last() shouldBe null
                layout.load() shouldBe FIRST
            }
        }
    }
})
