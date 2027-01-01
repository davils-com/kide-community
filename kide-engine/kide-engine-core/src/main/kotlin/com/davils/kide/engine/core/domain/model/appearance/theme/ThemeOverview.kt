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

package com.davils.kide.engine.core.domain.model.appearance.theme

import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kiro.application.core.domain.DomainModel

internal data class ThemeOverview(
    val themes: List<Theme>,
    val light: Setting<String?> = Setting(null),
    val dark: Setting<String?> = Setting(null),
    val areOwnAllowed: Boolean = true,
) : DomainModel {
    val missing: List<String>
        get() {
            val chosen = mapOf(false to light.value, true to dark.value)
            return chosen.mapNotNull { [isDark, id] -> id.takeIf { of(isDark).none { theme -> theme.id == id } } }
        }
}

internal fun ThemeOverview.of(isDark: Boolean): List<Theme> = themes.filter { theme -> theme.isDark == isDark }

internal fun ThemeOverview.choiceOf(isDark: Boolean): Setting<String?> = when (isDark) {
    true -> dark
    false -> light
}

internal fun ThemeOverview.shown(isDark: Boolean): Theme? {
    val fitting = of(isDark)
    val chosen = fitting.find { theme -> theme.id == choiceOf(isDark).value }
    return chosen ?: fitting.find(Theme::isBuiltIn)
}

internal fun ThemeOverview.isShown(theme: Theme): Boolean = shown(theme.isDark)?.id == theme.id
