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

package com.davils.kide.engine.core.presentation.window.start

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowClosing
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowOrigin
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.rememberChromeWindowState
import kotlinx.coroutines.flow.StateFlow

internal const val START_WINDOW: String = "start"

internal val START_WINDOW_SIZE: DpSize = DpSize(width = 1280.dp, height = 720.dp)

internal fun startWindow(
    projects: Destination<ProjectsRoute, *>,
    onboarding: Destination<OnboardingRoute, *>,
    creation: Destination<NewProjectRoute, *>,
    onboardingDue: StateFlow<Boolean>,
): WindowKind<NoController> = windowKind(id = START_WINDOW) {
    instances = WindowInstances.Single
    closing = WindowClosing.Children
    origin = WindowOrigin.State
    memory = WindowMemory.Forget
    start(projects, ProjectsRoute)
    destinations(projects, onboarding, creation)
    redirectWhen(condition = onboardingDue, to = OnboardingRoute)
}

@Composable
internal fun rememberStartWindowState(): ChromeWindowState =
    rememberChromeWindowState(window = rememberWindowState(size = START_WINDOW_SIZE))
