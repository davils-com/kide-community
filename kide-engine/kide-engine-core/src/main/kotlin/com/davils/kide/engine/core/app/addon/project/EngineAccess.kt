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

package com.davils.kide.engine.core.app.addon.project

import com.davils.kide.engine.core.app.addon.RunningAddons
import com.davils.kide.engine.core.app.addon.notice.NoticesAddon
import com.davils.kide.engine.core.app.addon.onboarding.OnboardingAddon
import com.davils.kide.engine.core.app.addon.settings.SettingsAddon
import com.davils.kide.engine.core.app.addon.settings.SettingsEntrance
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.OnboardingRepository
import com.davils.kide.engine.core.data.repository.notice.NoticeRepository
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.data.service.AppearanceService
import com.davils.kide.engine.core.data.service.LanguageService
import com.davils.kide.engine.core.data.service.project.ProjectService
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.translation.Translation

internal class EngineAccess(
    private val running: RunningAddons,
    private val projectsAddon: ProjectsAddon,
    private val recentAddon: RecentProjectsAddon,
    private val onboardingAddon: OnboardingAddon,
    private val noticesAddon: NoticesAddon,
    private val settingsAddon: SettingsAddon,
) {
    val service: ProjectService by lazy { running.of(projectsAddon) }

    val projects: ProjectRepository by lazy { ProjectRepository(service) }

    val recent: RecentProjectRepository by lazy { running.of(recentAddon) }

    val notices: NoticeRepository by lazy { NoticeRepository(running.of(noticesAddon).service) }

    val settings: SettingsEntrance by lazy { running.of(settingsAddon) }
    val onboarding: OnboardingRepository by lazy { running.of(onboardingAddon) }

    val appearance: AppearanceRepository by lazy {
        AppearanceRepository(AppearanceService(running.of(Navigation).appearance))
    }

    val language: LanguageRepository by lazy { LanguageRepository(LanguageService(running.of(Translation))) }

    val windows: WindowRouter by lazy { running.of(Navigation).windows }
}
