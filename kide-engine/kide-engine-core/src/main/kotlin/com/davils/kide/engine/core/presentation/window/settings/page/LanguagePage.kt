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

package com.davils.kide.engine.core.presentation.window.settings.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kide.engine.core.presentation.composable.labelOf
import com.davils.kide.engine.core.presentation.composable.slot.rememberPageLink
import com.davils.kide.engine.core.presentation.window.settings.composable.form.PluginSections
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsField
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsForm
import com.davils.kide.engine.core.presentation.window.settings.controller.language.LanguageController
import com.davils.kide.engine.core.presentation.window.settings.slot.PluginLanguagePage
import com.davils.kide.engine.core.presentation.window.settings.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.core.translation.text

private const val SYSTEM: String = ""

@Composable
internal fun LanguagePage(controller: LanguageController) {
    val state by controller.state.collectAsState()
    val link = rememberPageLink(controller, ::sharedOf)
    val texts = EngineTexts.settings.language
    val language = state.speech.language
    val system = texts.system.text()
    val options = state.speech.options.map { option -> option.tag to labelOf(option) }
    SettingsForm(title = texts.title, isFailed = state.isFailed) {
        SettingsField(label = texts.label, hint = texts.hint, isEnforced = language.isEnforced) {
            Select(
                selected = language.value ?: SYSTEM,
                onSelectedChange = { tag -> controller.speak(tag.ifEmpty { null }) },
                enabled = !language.isEnforced,
            ) {
                option(value = SYSTEM, label = system)
                separator()
                options.forEach { [tag, label] -> option(value = tag, label = label) }
            }
        }
        PluginSections(Slots.Language.Section) { access ->
            PluginLanguagePage(link = link, access = access, controller = controller)
        }
    }
}
