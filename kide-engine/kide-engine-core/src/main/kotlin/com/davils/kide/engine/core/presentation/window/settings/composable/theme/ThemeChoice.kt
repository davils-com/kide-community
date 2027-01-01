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

package com.davils.kide.engine.core.presentation.window.settings.composable.theme

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeOverview
import com.davils.kide.engine.core.domain.model.appearance.theme.choiceOf
import com.davils.kide.engine.core.domain.model.appearance.theme.of
import com.davils.kide.engine.core.domain.model.appearance.theme.shown
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsField
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.select.Select

@Composable
internal fun ThemeChoice(isDark: Boolean, overview: ThemeOverview, controller: ThemesController) {
    val texts = EngineTexts.settings.themes
    val [label, hint] = when (isDark) {
        true -> texts.dark.label to texts.dark.hint
        false -> texts.light.label to texts.light.hint
    }
    val choice = overview.choiceOf(isDark)
    val shown = overview.shown(isDark)
    val isMissing = choice.value != null && choice.value != shown?.id
    val options = overview.of(isDark).map { theme -> theme to nameOf(theme) }
    SettingsField(label = label, hint = texts.missing.takeIf { isMissing } ?: hint, isEnforced = choice.isEnforced) {
        Select(selected = shown, onSelectedChange = controller::choose, enabled = !choice.isEnforced) {
            options.forEach { [theme, name] -> option(value = theme, label = name) }
        }
    }
}
