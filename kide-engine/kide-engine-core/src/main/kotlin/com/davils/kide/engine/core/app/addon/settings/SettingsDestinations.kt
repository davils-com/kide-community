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

import com.davils.kide.engine.core.app.EngineContainer
import com.davils.kide.engine.core.app.addon.plugin.PluginSettingsPages
import com.davils.kide.engine.core.presentation.window.settings.AppearanceRoute
import com.davils.kide.engine.core.presentation.window.settings.LanguageRoute
import com.davils.kide.engine.core.presentation.window.settings.LogRoute
import com.davils.kide.engine.core.presentation.window.settings.PluginsRoute
import com.davils.kide.engine.core.presentation.window.settings.ThemesRoute
import com.davils.kide.engine.core.presentation.window.settings.appearanceDestination
import com.davils.kide.engine.core.presentation.window.settings.controller.appearance.AppearanceController
import com.davils.kide.engine.core.presentation.window.settings.controller.language.LanguageController
import com.davils.kide.engine.core.presentation.window.settings.controller.log.LogController
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginSettingsController
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kide.engine.core.presentation.window.settings.guardDraft
import com.davils.kide.engine.core.presentation.window.settings.languageDestination
import com.davils.kide.engine.core.presentation.window.settings.logDestination
import com.davils.kide.engine.core.presentation.window.settings.pluginSettingsDestination
import com.davils.kide.engine.core.presentation.window.settings.pluginsDestination
import com.davils.kide.engine.core.presentation.window.settings.themesDestination
import com.davils.kide.sdk.core.settings.SettingsRoute
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kontext.core.Scope

internal class SettingsDestinations(private val engine: EngineContainer) {
    val appearance: Destination<AppearanceRoute, AppearanceController> =
        appearanceDestination { page -> guarded(page).get() }

    val themes: Destination<ThemesRoute, ThemesController> = themesDestination { page -> guarded(page).get() }

    val language: Destination<LanguageRoute, LanguageController> =
        languageDestination { page -> guarded(page).get() }

    val log: Destination<LogRoute, LogController> = logDestination { page -> guarded(page).get() }

    val plugins: Destination<PluginsRoute, PluginsController> = pluginsDestination { page -> guarded(page).get() }

    val plugin: Destination<SettingsRoute, PluginSettingsController<*>> = pluginSettingsDestination(
        titleOf = { plugin -> engine.get<PluginSettingsPages>().titleOf(plugin) },
    ) { page ->
        val finder = guarded(page).get<PluginSettingsFinder>()
        checkNotNull(finder.find(page.route.plugin)) { "The plugin has no settings" }
    }

    val all: List<Destination<*, *>> = listOf(appearance, themes, language, log, plugins, plugin)

    private fun guarded(page: EntryContext<*>): Scope {
        val scope = engine.settingsOf(page)
        page.guardDraft(watchDraft = scope.get(), discardDraft = scope.get())
        return scope
    }
}
