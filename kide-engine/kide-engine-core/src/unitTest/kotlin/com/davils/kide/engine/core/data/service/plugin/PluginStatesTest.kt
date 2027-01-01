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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.mock.plugin.PluginStateMock
import com.davils.kide.engine.core.data.service.project.ProjectStates
import com.davils.kide.engine.core.data.service.project.menuConfiguration
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.fixture.project.withFiles
import com.davils.kide.sdk.core.project.Project
import com.davils.kore.kheck.Logger
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private val PLUGIN = AddonId("com.davils.echo")

private val PROJECT = Project(name = "Shop", root = Path.parse("project-abc://"))

private val FILE: Path = Path.parse("state://projects/abc/plugins/com.davils.echo/menu.yaml")

class PluginStatesTest : FunSpec({
    test("what a plugin remembers lies with the project and goes with it") {
        withFiles(tempdir()) { files, scope ->
            val states = PluginStates(files = files, scope = scope, faults = StateFaults(Logger.None))
            val kept = states.of(plugin = PLUGIN, definition = menuConfiguration)
            kept.read(PROJECT) shouldBe MenuShapeRecord()
            kept.update(PROJECT) { shape -> shape.copy(isOpen = false) } shouldBe true
            states.of(plugin = PLUGIN, definition = menuConfiguration).read(PROJECT)?.isOpen shouldBe false
            files.readText(FILE).getOrThrow() shouldContain "isOpen: false"

            ProjectStates(files).drop("abc")
            files.exists(FILE).getOrThrow() shouldBe false
            kept.read(PROJECT) shouldBe MenuShapeRecord()
        }
    }

    test("a broken file goes aside and is told") {
        withFiles(tempdir()) { files, scope ->
            val faults = StateFaults(Logger.None)
            val states = PluginStates(files = files, scope = scope, faults = faults)
            val kept = states.of(plugin = PLUGIN, definition = menuConfiguration)
            kept.update(PROJECT) { shape -> shape.copy(isOpen = false) } shouldBe true
            files.writeText(FILE, "isOpen: [").getOrThrow()
            kept.read(PROJECT) shouldBe MenuShapeRecord()
            faults.all.value.map { record -> record.fault } shouldBe listOf(FileFault.Refused)
        }
    }

    test("with sample data nothing is read and nothing is kept") {
        val kept = PluginStateMock().of(plugin = PLUGIN, definition = menuConfiguration)
        kept.update(PROJECT) { shape -> shape.copy(isOpen = false) } shouldBe true
        kept.read(PROJECT) shouldBe null
    }
})
