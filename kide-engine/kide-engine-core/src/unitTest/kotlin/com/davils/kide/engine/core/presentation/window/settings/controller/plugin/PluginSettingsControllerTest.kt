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

package com.davils.kide.engine.core.presentation.window.settings.controller.plugin

import com.davils.kide.engine.core.app.addon.settings.pluginSettingsControllerOf
import com.davils.kide.engine.core.data.dto.plugin.PluginSettingsRecord
import com.davils.kide.engine.core.data.mock.plugin.PluginSettingsMock
import com.davils.kide.engine.core.data.repository.plugin.PluginSettingsRepository
import com.davils.kide.engine.core.fixture.plugin.NoteSettings
import com.davils.kide.engine.core.fixture.started
import com.davils.kiro.translation.core.message.Message
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private const val TYPED: String = "typed"

private const val WHOLE: String = "typed3"

private val record: PluginSettingsRecord<NoteSettings> = PluginSettingsRecord(
    title = Message.of("Note"),
    icon = null,
    fields = emptyList(),
    values = NoteSettings(),
    enforced = emptySet(),
)

private fun controllerOf(source: PluginSettingsMock<NoteSettings>): PluginSettingsController<NoteSettings> =
    pluginSettingsControllerOf(PluginSettingsRepository(source))

class PluginSettingsControllerTest : FunSpec({
    context("the controller of the settings of a plugin") {
        test("shows a change at once and saves every one in its order") {
            val source = PluginSettingsMock(record)
            val controller = controllerOf(source)
            started(controller) {
                TYPED.indices.forEach { index ->
                    controller.change("text") { settings -> settings.copy(text = TYPED.take(index + 1)) }
                }
                controller.change("text") { settings -> settings.copy(text = settings.text + settings.lines) }
                val shown = controller.state.value
                shown.page.values.text shouldBe WHOLE
                val saved = controller.state.first { state -> state.isSettled }
                saved.page.values.text shouldBe WHOLE
                val kept = source.records.current()
                kept.values.text shouldBe WHOLE
            }
        }

        test("follows a change from elsewhere") {
            val source = PluginSettingsMock(record)
            val controller = controllerOf(source)
            started(controller) {
                source.write("text") { settings -> settings.copy(text = TYPED) } shouldBe true
                val _ = controller.state.first { state -> state.page.values.text == TYPED }
            }
        }

        test("tells that a change was not saved and keeps what the user typed") {
            val source = PluginSettingsMock(record = record, isWritable = false)
            val controller = controllerOf(source)
            started(controller) {
                controller.change("text") { settings -> settings.copy(text = TYPED) }
                val failed = controller.state.first { state -> state.isFailed }
                failed.page.values.text shouldBe TYPED
                val kept = source.records.current()
                kept.values.text shouldBe NoteSettings().text
            }
        }
    }
})
