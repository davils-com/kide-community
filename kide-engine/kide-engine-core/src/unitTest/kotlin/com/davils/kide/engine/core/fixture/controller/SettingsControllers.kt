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

package com.davils.kide.engine.core.fixture.controller

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.DraftRepository
import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginSettingsRepository
import com.davils.kide.engine.core.domain.usecase.WatchHeadings
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseColorScheme
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseFontSize
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseInterfaceScale
import com.davils.kide.engine.core.domain.usecase.appearance.ResetDisplay
import com.davils.kide.engine.core.domain.usecase.appearance.WatchDisplay
import com.davils.kide.engine.core.domain.usecase.draft.ApplyDraft
import com.davils.kide.engine.core.domain.usecase.draft.DiscardDraft
import com.davils.kide.engine.core.domain.usecase.draft.WatchDraft
import com.davils.kide.engine.core.domain.usecase.language.ChooseLanguage
import com.davils.kide.engine.core.domain.usecase.language.WatchSpeech
import com.davils.kide.engine.core.domain.usecase.log.ChooseVerbosity
import com.davils.kide.engine.core.domain.usecase.log.LimitLogAge
import com.davils.kide.engine.core.domain.usecase.log.LimitLogSize
import com.davils.kide.engine.core.domain.usecase.log.WatchProtocol
import com.davils.kide.engine.core.domain.usecase.plugin.AllowUnsignedPlugins
import com.davils.kide.engine.core.domain.usecase.plugin.ChangePluginSettings
import com.davils.kide.engine.core.domain.usecase.plugin.EnablePlugin
import com.davils.kide.engine.core.domain.usecase.plugin.InspectPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.InstallPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.UninstallPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.WatchPluginSettings
import com.davils.kide.engine.core.domain.usecase.plugin.WatchPlugins
import com.davils.kide.engine.core.domain.usecase.theme.ChangeTheme
import com.davils.kide.engine.core.domain.usecase.theme.ChooseTheme
import com.davils.kide.engine.core.domain.usecase.theme.CreateTheme
import com.davils.kide.engine.core.domain.usecase.theme.ExportTheme
import com.davils.kide.engine.core.domain.usecase.theme.ImportTheme
import com.davils.kide.engine.core.domain.usecase.theme.RemoveTheme
import com.davils.kide.engine.core.domain.usecase.theme.WatchThemes
import com.davils.kide.engine.core.presentation.window.settings.SettingsWindowController
import com.davils.kide.engine.core.presentation.window.settings.controller.appearance.AppearanceController
import com.davils.kide.engine.core.presentation.window.settings.controller.language.LanguageController
import com.davils.kide.engine.core.presentation.window.settings.controller.log.LogController
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginSettingsController
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController

internal fun windowControllerOf(headings: HeadingRepository, draft: DraftRepository): SettingsWindowController =
    SettingsWindowController(
        watchHeadings = WatchHeadings(headings),
        watchDraft = WatchDraft(draft),
        applyDraft = ApplyDraft(draft),
        discardDraft = DiscardDraft(draft),
    )

internal fun appearanceControllerOf(repository: AppearanceRepository): AppearanceController = AppearanceController(
    watchDisplay = WatchDisplay(repository),
    chooseColorScheme = ChooseColorScheme(repository),
    chooseFontSize = ChooseFontSize(repository),
    chooseInterfaceScale = ChooseInterfaceScale(repository),
    resetDisplay = ResetDisplay(repository),
)

internal fun languageControllerOf(repository: LanguageRepository): LanguageController = LanguageController(
    watchSpeech = WatchSpeech(repository),
    chooseLanguage = ChooseLanguage(repository),
)

internal fun logControllerOf(repository: LogRepository): LogController = LogController(
    watchProtocol = WatchProtocol(repository),
    chooseVerbosity = ChooseVerbosity(repository),
    limitAge = LimitLogAge(repository),
    limitSize = LimitLogSize(repository),
)

internal fun pluginsControllerOf(repository: PluginRepository): PluginsController = PluginsController(
    watchPlugins = WatchPlugins(repository),
    inspectPlugin = InspectPlugin(repository),
    installPlugin = InstallPlugin(repository),
    enablePlugin = EnablePlugin(repository),
    uninstallPlugin = UninstallPlugin(repository),
    allowUnsignedPlugins = AllowUnsignedPlugins(repository),
)

internal fun <T> pluginSettingsControllerOf(repository: PluginSettingsRepository<T>): PluginSettingsController<T> =
    PluginSettingsController(
        watchSettings = WatchPluginSettings(repository),
        changeSettings = ChangePluginSettings(repository),
    )

internal fun themesControllerOf(themes: ThemeRepository, appearance: AppearanceRepository): ThemesController =
    ThemesController(
        watchThemes = WatchThemes(themes = themes, appearance = appearance),
        chooseTheme = ChooseTheme(appearance),
        createTheme = CreateTheme(themes),
        changeTheme = ChangeTheme(themes),
        removeTheme = RemoveTheme(themes = themes, appearance = appearance),
        importTheme = ImportTheme(themes),
        exportTheme = ExportTheme(themes),
    )
