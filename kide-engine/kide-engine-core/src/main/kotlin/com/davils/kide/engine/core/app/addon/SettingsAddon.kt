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

package com.davils.kide.engine.core.app.addon

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.extension.Extensions
import com.davils.katalog.directories.StorageDirectories
import com.davils.kheck.konfig.loggingConfiguration
import com.davils.kide.engine.core.app.addon.plugin.PluginsAddon
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginSettingsRepository
import com.davils.kide.engine.core.data.service.AppearanceService
import com.davils.kide.engine.core.data.service.LanguageService
import com.davils.kide.engine.core.data.service.log.LogService
import com.davils.kide.engine.core.infrastructure.hostLocationOf
import com.davils.kide.engine.core.presentation.settings.appearanceDestination
import com.davils.kide.engine.core.presentation.settings.languageDestination
import com.davils.kide.engine.core.presentation.settings.logDestination
import com.davils.kide.engine.core.presentation.settings.pluginSettingsDestination
import com.davils.kide.engine.core.presentation.settings.pluginsDestination
import com.davils.kide.engine.core.presentation.settings.settingsMenu
import com.davils.kide.engine.core.presentation.settings.settingsWindow
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kide.sdk.core.settings.SettingsPages
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.navigation.Destinations
import com.davils.kiro.application.addon.navigation.MenuEntries
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.WindowKinds
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.shortcut.ShortcutHandlings
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.shortcutHandling
import com.davils.kiro.application.addon.translation.Translation

private const val ID: String = "com.davils.kide.settings"

internal typealias SettingsAddon = Addon<UnconfiguredBuilder, Unconfigured, WindowKind<*>>

private val ShowSettings: ShortcutAction = shortcutAction(id = "kide.settings", title = EngineTexts.settings.title) {
    binding(shortcut("S", KeyModifier.Primary, KeyModifier.Alt))
}

internal fun settingsAddon(directories: StorageDirectories, plugins: PluginsAddon): SettingsAddon =
    createAddon(id = ID) {
        val pages = declare(SettingsPages)
        val installed = requires(plugins)
        val configs = requires(Config)
        val translator = requires(Translation)
        val router = requires(Navigation)
        val _ = requires(Shortcuts)
        val appearance = appearanceDestination { AppearanceRepository(AppearanceService(router.get().appearance)) }
        val language = languageDestination { LanguageRepository(LanguageService(translator.get())) }
        val log = logDestination {
            val config = checkNotNull(configs.get().find(loggingConfiguration)) { "The logging has no configuration" }
            LogRepository(LogService(config = config, locate = directories::hostLocationOf))
        }
        val plugin = pluginsDestination { installed.get() }
        val window = settingsWindow(start = appearance)
        extend(Destinations, appearance)
        extend(Destinations, language)
        extend(Destinations, log)
        extend(Destinations, plugin)
        val settings = pluginSettingsDestination { id ->
            val icons = installed.get().icons()
            settingsOf(plugin = id, pages = pages, configs = configs.get(), icon = icons[id.value])
        }
        extend(Destinations, settings)
        extend(MenuEntries, settingsMenu(appearance = appearance, language = language, log = log, plugins = plugin))
        extend(WindowKinds, window)
        extend(ShortcutHandlings, shortcutHandling(ShowSettings) { val _ = router.get().windows.open(window) })
        start { window }
    }

private fun settingsOf(
    plugin: AddonId,
    pages: Extensions<SettingsPage<*>>,
    configs: Configs,
    icon: PluginIcon?,
): PluginSettingsRepository<*>? {
    val found = pages.values.value.find { page -> page.value.plugin == plugin } ?: return null
    return repositoryOf(page = found.value, configs = configs, icon = icon)
}

private fun <T> repositoryOf(
    page: SettingsPage<T>,
    configs: Configs,
    icon: PluginIcon?,
): PluginSettingsRepository<T>? {
    val config = configs.find(page.definition) ?: return null
    return PluginSettingsRepository(page = page, config = config, icon = icon)
}
