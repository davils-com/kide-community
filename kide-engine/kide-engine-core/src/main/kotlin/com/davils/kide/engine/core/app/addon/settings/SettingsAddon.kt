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
import com.davils.katalog.directories.StorageDirectories
import com.davils.kheck.konfig.loggingConfiguration
import com.davils.kide.engine.core.app.addon.onboarding.OnboardingGate
import com.davils.kide.engine.core.app.addon.plugin.PluginsAddon
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.DraftRepository
import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.service.AppearanceService
import com.davils.kide.engine.core.data.service.HeadingService
import com.davils.kide.engine.core.data.service.LanguageService
import com.davils.kide.engine.core.data.service.draft.AppearanceDraftService
import com.davils.kide.engine.core.data.service.draft.DraftService
import com.davils.kide.engine.core.data.service.draft.LanguageDraftService
import com.davils.kide.engine.core.data.service.draft.LogDraftService
import com.davils.kide.engine.core.data.service.draft.PluginDraftService
import com.davils.kide.engine.core.data.service.log.LogService
import com.davils.kide.engine.core.domain.usecase.draft.DiscardDraft
import com.davils.kide.engine.core.domain.usecase.draft.WatchDraft
import com.davils.kide.engine.core.infrastructure.hostLocationOf
import com.davils.kide.engine.core.presentation.window.settings.PluginsRoute
import com.davils.kide.engine.core.presentation.window.settings.appearanceDestination
import com.davils.kide.engine.core.presentation.window.settings.guardDraft
import com.davils.kide.engine.core.presentation.window.settings.languageDestination
import com.davils.kide.engine.core.presentation.window.settings.logDestination
import com.davils.kide.engine.core.presentation.window.settings.pluginSettingsDestination
import com.davils.kide.engine.core.presentation.window.settings.pluginsDestination
import com.davils.kide.engine.core.presentation.window.settings.settingsMenu
import com.davils.kide.engine.core.presentation.window.settings.settingsWindow
import com.davils.kide.engine.core.presentation.window.start.pluginsEntry
import com.davils.kide.engine.core.presentation.window.start.settingsEntry
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.settings.SettingsPages
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.navigation.Destinations
import com.davils.kiro.application.addon.navigation.MenuEntries
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.WindowKinds
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.application.addon.shortcut.ShortcutHandlings
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.shortcutHandling
import com.davils.kiro.application.addon.translation.Translation

private const val ID: String = "com.davils.kide.settings"

internal typealias SettingsAddon = Addon<UnconfiguredBuilder, Unconfigured, SettingsEntrance>

private val ShowSettings: ShortcutAction = shortcutAction(id = "kide.settings", title = EngineTexts.settings.title) {
    binding(shortcut("S", KeyModifier.Primary, KeyModifier.Alt))
}

internal fun settingsAddon(
    directories: StorageDirectories,
    plugins: PluginsAddon,
    gate: OnboardingGate,
): SettingsAddon = createAddon(id = ID) {
    val pages = declare(SettingsPages)
    val installed = requires(plugins)
    val configs = requires(Config)
    val translator = requires(Translation)
    val router = requires(Navigation)
    val _ = requires(Shortcuts)
    val draft = DraftService()
    val drafts = DraftRepository(draft)
    val guard = { context: EntryContext<*> ->
        context.guardDraft(watchDraft = WatchDraft(drafts), discardDraft = DiscardDraft(drafts))
    }
    val appearance = appearanceDestination { context ->
        guard(context)
        val service = AppearanceService(router.get().appearance)
        appearanceControllerOf(AppearanceRepository(AppearanceDraftService(source = service, draft = draft)))
    }
    val language = languageDestination { context ->
        guard(context)
        val service = LanguageService(translator.get())
        languageControllerOf(LanguageRepository(LanguageDraftService(source = service, draft = draft)))
    }
    val log = logDestination { context ->
        guard(context)
        val config = checkNotNull(configs.get().find(loggingConfiguration)) { "The logging has no configuration" }
        val service = LogService(config = config, locate = directories::hostLocationOf)
        logControllerOf(LogRepository(LogDraftService(source = service, draft = draft)))
    }
    val plugin = pluginsDestination { context ->
        guard(context)
        pluginsControllerOf(PluginRepository(PluginDraftService(source = installed.get(), draft = draft)))
    }
    val window = settingsWindow(start = appearance) {
        val headings = headingsOf(pages = pages, plugins = PluginRepository(installed.get()).overview)
        val service = HeadingService(pages = headings, formats = translator.get().formats)
        windowControllerOf(headings = HeadingRepository(service), draft = drafts)
    }
    listOf(appearance, language, log, plugin).forEach { page -> extend(Destinations, page) }
    val finder = PluginSettingsFinder(
        pages = pages,
        configs = configs::get,
        plugins = { PluginRepository(installed.get()) },
        draft = draft,
    )
    val settings = pluginSettingsDestination(titleOf = finder::titleOf) { context ->
        guard(context)
        val found = checkNotNull(finder.find(context.route.plugin)) { "The plugin has no settings" }
        pluginSettingsControllerOf(found)
    }
    extend(Destinations, settings)
    extend(MenuEntries, settingsMenu(appearance = appearance, language = language, log = log, plugins = plugin))
    val entrance = SettingsEntrance(gate = gate, window = window) { router.get().windows }
    extend(MenuEntries, pluginsEntry { entrance.open(PluginsRoute) })
    extend(MenuEntries, settingsEntry { entrance.open() })
    extend(WindowKinds, window)
    extend(ShortcutHandlings, shortcutHandling(ShowSettings) { entrance.open() })
    start { entrance }
}
