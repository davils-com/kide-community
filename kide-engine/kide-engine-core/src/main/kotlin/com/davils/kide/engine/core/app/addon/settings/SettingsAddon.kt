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

package com.davils.kide.engine.core.app.addon.settings

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.engine.core.app.EngineContainer
import com.davils.kide.engine.core.app.addon.project.EngineKinds
import com.davils.kide.engine.core.presentation.window.settings.PluginsRoute
import com.davils.kide.engine.core.presentation.window.settings.settingsMenu
import com.davils.kide.engine.core.presentation.window.start.pluginsEntry
import com.davils.kide.engine.core.presentation.window.start.settingsEntry
import com.davils.kide.sdk.core.settings.SettingsWindow
import com.davils.kiro.application.addon.navigation.Destinations
import com.davils.kiro.application.addon.navigation.MenuEntries
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.WindowKinds
import com.davils.kiro.application.addon.navigation.route.Route

private const val ID: String = SettingsWindow.ADDON

private const val FIRST: Int = -1

internal typealias SettingsAddon = Addon<UnconfiguredBuilder, Unconfigured, SettingsWindow>

internal fun settingsAddon(engine: EngineContainer, kinds: EngineKinds): SettingsAddon = createAddon(id = ID) {
    val _ = requires(Navigation)
    val pages = kinds.settingsPages
    val open: suspend (Route?) -> Boolean = { route -> engine.get<SettingsEntrance>().open(route) }
    val menu = settingsMenu(
        appearance = pages.appearance,
        themes = pages.themes,
        language = pages.language,
        log = pages.log,
        plugins = pages.plugins,
    )
    pages.all.forEach { page -> extend(Destinations, page) }
    extend(MenuEntries, menu, order = FIRST)
    extend(MenuEntries, pluginsEntry { val _ = open(PluginsRoute) }, order = FIRST)
    extend(MenuEntries, settingsEntry { val _ = open(null) }, order = FIRST)
    extend(WindowKinds, kinds.settings)
    start { SettingsWindow { route -> open(route) } }
}
