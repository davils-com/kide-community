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

package com.davils.kide.engine.core.presentation.window.settings

import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.settings.topic.SettingsTopic
import com.davils.kide.sdk.core.settings.topic.topic
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.route.Destination

private val Display: SettingsTopic =
    SettingsTopic(id = "display", title = EngineTexts.settings.topic.display, icon = IconKey("monitor"))

private val Appearance: SettingsTopic =
    SettingsTopic(id = "appearance", title = EngineTexts.settings.topic.appearance, icon = IconKey("palette"))

private val Plugins: SettingsTopic = SettingsTopic(
    id = SettingsTopic.Plugins.id,
    title = EngineTexts.settings.topic.plugins,
    icon = SettingsTopic.Plugins.icon,
)

internal fun settingsMenu(
    appearance: Destination<*, *>,
    themes: Destination<*, *>,
    language: Destination<*, *>,
    log: Destination<*, *>,
    plugins: Destination<*, *>,
): Menu = menu(Menus.Settings) {
    topic(Display) {
        topic(Appearance) {
            item(destination = appearance, icon = IconKey("sliders-horizontal"))
            item(destination = themes, icon = IconKey("swatch-book"))
        }
        item(destination = language, icon = IconKey("languages"))
    }
    item(destination = log, icon = IconKey("scroll-text"))
    topic(Plugins) { item(destination = plugins, icon = IconKey("blocks")) }
}
