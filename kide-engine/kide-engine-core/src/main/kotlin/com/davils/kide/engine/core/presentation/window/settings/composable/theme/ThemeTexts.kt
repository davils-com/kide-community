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
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeOwner
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.translation.text

internal val ThemeProblem.message: Message
    get() {
        val texts = EngineTexts.settings.themes.problem
        return when (this) {
            ThemeProblem.Unreadable -> texts.unreadable
            ThemeProblem.TooLarge -> texts.tooLarge
            ThemeProblem.Newer -> texts.newer
            ThemeProblem.Invalid -> texts.invalid
            ThemeProblem.NotSaved -> texts.notSaved
            ThemeProblem.NotExported -> texts.notExported
        }
    }

private val ThemeOwner.message: Message
    get() {
        val texts = EngineTexts.settings.themes.owner
        return when (this) {
            ThemeOwner.Kide -> texts.kide
            ThemeOwner.Plugin -> texts.plugin
            ThemeOwner.Computer -> texts.computer
            ThemeOwner.User -> texts.user
            ThemeOwner.Administrator -> texts.administrator
        }
    }

@Composable
internal fun nameOf(theme: Theme): String {
    if (!theme.isBuiltIn) return theme.name
    val texts = EngineTexts.settings.appearance.scheme
    val name = texts.dark.takeIf { theme.isDark } ?: texts.light
    return name.text()
}

@Composable
internal fun aboutOf(theme: Theme): String {
    val texts = EngineTexts.settings.themes.about
    val owner = theme.owner.message.text()
    return when (theme.isDark) {
        true -> texts.dark(owner).text()
        false -> texts.light(owner).text()
    }
}
