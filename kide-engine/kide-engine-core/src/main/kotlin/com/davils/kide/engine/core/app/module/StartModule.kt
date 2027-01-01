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

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseColorScheme
import com.davils.kide.engine.core.domain.usecase.appearance.WatchDisplay
import com.davils.kide.engine.core.domain.usecase.language.ChooseLanguage
import com.davils.kide.engine.core.domain.usecase.language.WatchSpeech
import com.davils.kide.engine.core.domain.usecase.onboarding.FinishOnboarding
import com.davils.kide.engine.core.domain.usecase.onboarding.KeepOnboarding
import com.davils.kide.engine.core.presentation.window.start.NewProjectRoute
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kontext.core.Module
import com.davils.kontext.core.definition.ScopeBuilder
import com.davils.kontext.core.definition.factoryOf
import com.davils.kontext.core.module

private val SINGLE: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal val startModule: Module = module("kide.start") {
    scope(Scopes.Start) {
        provided<WindowHandle>()
        onboarding()
        projects()
    }
}

private fun ScopeBuilder.onboarding() {
    scoped { AppearanceRepository(get()) }
    scoped { LanguageRepository(get()) }
    factoryOf(::WatchDisplay)
    factoryOf(::ChooseColorScheme)
    factoryOf(::WatchSpeech)
    factoryOf(::ChooseLanguage)
    factoryOf(::KeepOnboarding)
    factoryOf(::FinishOnboarding)
    factoryOf(::OnboardingController)
}

private fun ScopeBuilder.projects() {
    factory {
        val window = get<WindowHandle>()
        ProjectsController(
            watchRecent = get(),
            openProject = get(),
            forgetProject = get(),
            refreshRecent = get(),
            entrance = get(),
            onCreate = { val _ = window.pages.navigate(NewProjectRoute, SINGLE) },
        )
    }
    factory {
        val window = get<WindowHandle>()
        NewProjectController(
            watchRecent = get(),
            watchKinds = get(),
            planProject = get(),
            createProject = get(),
            entrance = get(),
            onLeave = { val _ = window.pages.back() },
        )
    }
}
