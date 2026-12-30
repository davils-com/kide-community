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

package com.davils.kide.engine.core.presentation.window.project

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowClosing
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowOrigin
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.rememberChromeWindowState

internal const val PROJECT_WINDOW: String = "project"

internal val PROJECT_WINDOW_SIZE: DpSize = DpSize(width = 1280.dp, height = 860.dp)

internal fun projectWindow(
    home: Destination<HomeRoute, *>,
    create: (key: String) -> ProjectController,
): WindowKind<ProjectController> = windowKind(id = PROJECT_WINDOW) {
    closing = WindowClosing.Children
    origin = WindowOrigin.State
    memory = WindowMemory.Forget
    start(home)
    controller { context ->
        val route = context.routes.filterIsInstance<HomeRoute>().first()
        create(route.project)
    }
}

@Composable
internal fun rememberProjectWindowState(): ChromeWindowState =
    rememberChromeWindowState(window = rememberWindowState(size = PROJECT_WINDOW_SIZE))
