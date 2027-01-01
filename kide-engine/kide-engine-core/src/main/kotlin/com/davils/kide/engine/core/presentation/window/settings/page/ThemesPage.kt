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
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kide.engine.core.presentation.composable.slot.rememberPageLink
import com.davils.kide.engine.core.presentation.window.settings.composable.form.PluginSections
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsForm
import com.davils.kide.engine.core.presentation.window.settings.composable.search.LocalSearchedPage
import com.davils.kide.engine.core.presentation.window.settings.composable.theme.ThemeChoice
import com.davils.kide.engine.core.presentation.window.settings.composable.theme.ThemeList
import com.davils.kide.engine.core.presentation.window.settings.composable.theme.editor.ThemeEditor
import com.davils.kide.engine.core.presentation.window.settings.composable.theme.message
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kide.engine.core.presentation.window.settings.slot.PluginThemesPage
import com.davils.kide.engine.core.presentation.window.settings.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun ThemesPage(controller: ThemesController) {
    val state by controller.state.collectAsState()
    val link = rememberPageLink(controller, ::sharedOf)
    val searched = LocalSearchedPage.current
    val edited = state.edited.takeIf { searched.isWhole }
    val texts = EngineTexts.settings.themes
    val title = edited?.let { theme -> Message.of(theme.name) } ?: texts.title
    SettingsForm(title = title, isFailed = false) {
        state.problem?.let { problem -> ProblemAlert(problem) }
        edited?.let { theme -> key(theme.id) { ThemeEditor(theme = theme, controller = controller) } }
        if (edited == null) {
            ThemeChoice(isDark = false, overview = state.overview, controller = controller)
            ThemeChoice(isDark = true, overview = state.overview, controller = controller)
            ThemeList(overview = state.overview, controller = controller)
            PluginSections(Slots.Themes.Section) { access ->
                PluginThemesPage(link = link, access = access, controller = controller)
            }
        }
    }
}

@Composable
private fun ProblemAlert(problem: ThemeProblem) {
    val texts = EngineTexts.settings.themes.problem
    Alert(variant = AlertVariant.Destructive, icon = Lucide.Info) {
        AlertTitle(texts.title.text())
        AlertDescription(problem.message.text())
    }
}
