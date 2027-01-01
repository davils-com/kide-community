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

package com.davils.kide.engine.core.app.module

import com.davils.kide.engine.core.app.addon.settings.PluginSettingsFinder
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.DraftRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.service.draft.AppearanceDraftService
import com.davils.kide.engine.core.data.service.draft.DraftService
import com.davils.kide.engine.core.data.service.draft.LanguageDraftService
import com.davils.kide.engine.core.data.service.draft.LogDraftService
import com.davils.kide.engine.core.data.service.draft.PluginDraftService
import com.davils.kide.engine.core.data.service.draft.ThemeDraftService
import com.davils.kide.engine.core.data.source.DraftSource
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
import com.davils.kide.engine.core.domain.usecase.plugin.EnablePlugin
import com.davils.kide.engine.core.domain.usecase.plugin.InspectPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.InstallPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.UninstallPlugin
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
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kontext.core.Module
import com.davils.kontext.core.Qualifier
import com.davils.kontext.core.definition.ScopeBuilder
import com.davils.kontext.core.definition.bind
import com.davils.kontext.core.definition.factoryOf
import com.davils.kontext.core.definition.scopedOf
import com.davils.kontext.core.module

private val Drafted: Qualifier = Qualifier("kide.drafted")

internal val settingsModule: Module = module("kide.settings") {
    scope(Scopes.Settings) {
        provided<WindowHandle>()
        scopedOf(::DraftService).bind<DraftSource>()
        scoped { DraftRepository(get()) }
        factoryOf(::WatchDraft)
        factoryOf(::ApplyDraft)
        factoryOf(::DiscardDraft)
        factoryOf(::SettingsWindowController)
        appearance()
        themes()
        language()
        log()
        plugins()
    }
}

private fun ScopeBuilder.appearance() {
    scoped { AppearanceRepository(AppearanceDraftService(source = get(), draft = get())) }
    factoryOf(::WatchDisplay)
    factoryOf(::ChooseColorScheme)
    factoryOf(::ChooseFontSize)
    factoryOf(::ChooseInterfaceScale)
    factoryOf(::ResetDisplay)
    factoryOf(::AppearanceController)
}

private fun ScopeBuilder.themes() {
    scoped { ThemeRepository(ThemeDraftService(source = get(), draft = get())) }
    factoryOf(::WatchThemes)
    factoryOf(::ChooseTheme)
    factoryOf(::CreateTheme)
    factoryOf(::ChangeTheme)
    factoryOf(::RemoveTheme)
    factoryOf(::ImportTheme)
    factoryOf(::ExportTheme)
    factoryOf(::ThemesController)
}

private fun ScopeBuilder.language() {
    scoped { LanguageRepository(LanguageDraftService(source = get(), draft = get())) }
    factoryOf(::WatchSpeech)
    factoryOf(::ChooseLanguage)
    factoryOf(::LanguageController)
}

private fun ScopeBuilder.log() {
    scoped { LogRepository(LogDraftService(source = get(), draft = get())) }
    factoryOf(::WatchProtocol)
    factoryOf(::ChooseVerbosity)
    factoryOf(::LimitLogAge)
    factoryOf(::LimitLogSize)
    factoryOf(::LogController)
}

private fun ScopeBuilder.plugins() {
    scoped(Drafted) { PluginRepository(PluginDraftService(source = get(), draft = get())) }
    factory { WatchPlugins(get(Drafted)) }
    factory { InspectPlugin(get(Drafted)) }
    factory { InstallPlugin(get(Drafted)) }
    factory { EnablePlugin(get(Drafted)) }
    factory { UninstallPlugin(get(Drafted)) }
    factory { AllowUnsignedPlugins(get(Drafted)) }
    factoryOf(::PluginsController)
    scopedOf(::PluginSettingsFinder)
}
