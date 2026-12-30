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

import androidx.compose.runtime.key
import com.davils.kide.engine.core.app.addon.onboarding.onboardingControllerOf
import com.davils.kide.engine.core.presentation.window.project.HomeRoute
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.homeDestination
import com.davils.kide.engine.core.presentation.window.start.NewProjectRoute
import com.davils.kide.engine.core.presentation.window.start.OnboardingRoute
import com.davils.kide.engine.core.presentation.window.start.ProjectsRoute
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectEntrance
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kide.engine.core.presentation.window.start.newProjectDestination
import com.davils.kide.engine.core.presentation.window.start.onboardingDestination
import com.davils.kide.engine.core.presentation.window.start.projectsDestination
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions

private val SINGLE: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal class EngineDestinations(
    private val access: EngineAccess,
    entrance: ProjectEntrance,
    leave: (key: String) -> Unit,
) {
    val home: Destination<HomeRoute, ProjectController> = homeDestination(titleOf = ::titleOf) { context ->
        val key = context.route.project
        projectControllerOf(key = key, projects = access.projects, onClose = { leave(key) })
    }

    val projects: Destination<ProjectsRoute, ProjectsController> = projectsDestination { context ->
        val pages = context.pages
        projectsControllerOf(
            projects = access.projects,
            recent = access.recent,
            entrance = entrance,
            onCreate = { val _ = pages.navigate(NewProjectRoute, SINGLE) },
        )
    }

    val creation: Destination<NewProjectRoute, NewProjectController> = newProjectDestination { context ->
        val pages = context.pages
        newProjectControllerOf(
            projects = access.projects,
            recent = access.recent,
            entrance = entrance,
            onLeave = { val _ = pages.back() },
        )
    }

    val onboarding: Destination<OnboardingRoute, OnboardingController> = onboardingDestination { _ ->
        onboardingControllerOf(
            appearance = access.appearance,
            language = access.language,
            onboarding = access.onboarding,
        )
    }

    private fun titleOf(route: HomeRoute): String {
        val open = access.projects.projects.current()
        val project = open.find { project -> project.key == route.project }
        return project?.name.orEmpty()
    }
}
