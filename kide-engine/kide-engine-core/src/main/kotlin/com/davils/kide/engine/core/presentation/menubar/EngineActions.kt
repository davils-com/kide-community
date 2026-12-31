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

package com.davils.kide.engine.core.presentation.menubar

import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut

internal object EngineActions {
    private val texts = EngineTexts.menuBar

    val NewProject: ShortcutAction = shortcutAction(id = "kide.project.new", title = texts.project.new) {
        binding(shortcut("N", KeyModifier.Primary, KeyModifier.Shift))
    }

    val OpenProject: ShortcutAction = shortcutAction(id = "kide.project.open", title = texts.project.open) {
        binding(shortcut("O", KeyModifier.Primary))
    }

    val ShowProjects: ShortcutAction = shortcutAction(id = "kide.project.show", title = EngineTexts.project.show)

    val CloseProject: ShortcutAction = shortcutAction(id = "kide.project.close", title = EngineTexts.project.close)

    val ShowSettings: ShortcutAction = shortcutAction(id = "kide.settings", title = EngineTexts.settings.title) {
        binding(shortcut("S", KeyModifier.Primary, KeyModifier.Alt))
    }

    val ShowPlugins: ShortcutAction =
        shortcutAction(id = "kide.settings.plugins", title = EngineTexts.settings.topic.plugins)

    val ShowLog: ShortcutAction = shortcutAction(id = "kide.settings.log", title = EngineTexts.settings.log.title)

    val ShowAbout: ShortcutAction = shortcutAction(id = "kide.about", title = EngineTexts.about.title)

    val Quit: ShortcutAction = shortcutAction(id = "kide.quit", title = EngineTexts.tray.quit) {
        binding(shortcut("Q", KeyModifier.Primary))
    }
}
