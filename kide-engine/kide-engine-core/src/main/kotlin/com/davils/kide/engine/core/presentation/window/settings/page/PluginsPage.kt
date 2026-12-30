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
import androidx.compose.runtime.key
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsForm
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.InstallDialog
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.PluginDrop
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.PluginItem
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.RemoveDialog
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.UnsignedDialog
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.UnsignedField
import com.davils.kide.engine.core.presentation.window.settings.composable.plugin.textOf
import com.davils.kide.engine.core.presentation.window.settings.composable.search.Findable
import com.davils.kide.engine.core.presentation.window.settings.composable.search.LocalSearchedPage
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun PluginsPage(controller: PluginsController) {
    val state by controller.state.collectAsState()
    val texts = EngineTexts.settings.plugins
    SettingsForm(title = texts.title, isFailed = false) {
        if (state.isSafeMode) Notice(texts.safeMode)
        if (state.unsigned.isRequested) Notice(texts.unsignedAllowed)
        if (LocalSearchedPage.current.isWhole) PluginDrop(controller = controller, isEnabled = !state.isBusy)
        state.refusal?.let { refusal -> RefusalAlert(refusal) }
        if (state.plugins.isEmpty()) Text(texts.none.text())
        state.plugins.forEach { plugin ->
            key(plugin.id) {
                Findable(Message.of(plugin.name)) {
                    PluginItem(plugin = plugin, controller = controller, isEnabled = !state.isBusy)
                }
            }
        }
        UnsignedField(choice = state.unsigned.choice, isEnabled = !state.isBusy, controller = controller)
    }
    UnsignedDialog(isOpen = state.isAsking, controller = controller)
    InstallDialog(offer = state.offer, controller = controller)
    RemoveDialog(plugin = state.leaving, controller = controller)
}

@Composable
private fun RefusalAlert(refusal: Refusal) {
    val texts = EngineTexts.settings.plugins.refusal
    Alert(variant = AlertVariant.Destructive, icon = Lucide.Info) {
        AlertTitle(texts.title.text())
        AlertDescription(textOf(refusal))
    }
}

@Composable
private fun Notice(message: Message) {
    Alert(variant = AlertVariant.Warning, icon = Lucide.Info) { AlertDescription(message.text()) }
}
