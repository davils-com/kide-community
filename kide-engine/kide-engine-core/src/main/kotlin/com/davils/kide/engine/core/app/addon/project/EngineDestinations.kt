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

import com.davils.kide.engine.core.app.EngineContainer
import com.davils.kide.engine.core.app.ProjectKey
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.presentation.window.project.HomeRoute
import com.davils.kide.engine.core.presentation.window.project.controller.home.HomeController
import com.davils.kide.engine.core.presentation.window.project.homeDestination
import com.davils.kide.engine.core.presentation.window.start.NewProjectRoute
import com.davils.kide.engine.core.presentation.window.start.OnboardingRoute
import com.davils.kide.engine.core.presentation.window.start.ProjectsRoute
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kide.engine.core.presentation.window.start.newProjectDestination
import com.davils.kide.engine.core.presentation.window.start.onboardingDestination
import com.davils.kide.engine.core.presentation.window.start.projectsDestination
import com.davils.kiro.application.addon.navigation.route.Destination

internal class EngineDestinations(private val engine: EngineContainer) {
    val home: Destination<HomeRoute, HomeController> = homeDestination(titleOf = ::titleOf) { page ->
        engine.projectOf(page, ProjectKey(page.route.project)).get()
    }

    val projects: Destination<ProjectsRoute, ProjectsController> =
        projectsDestination { page -> engine.startOf(page).get() }

    val creation: Destination<NewProjectRoute, NewProjectController> =
        newProjectDestination { page -> engine.startOf(page).get() }

    val onboarding: Destination<OnboardingRoute, OnboardingController> =
        onboardingDestination { page -> engine.startOf(page).get() }

    private fun titleOf(route: HomeRoute): String {
        val repository = engine.get<ProjectRepository>()
        val project = repository.projects.current().find { project -> project.key == route.project }
        return project?.name.orEmpty()
    }
}
