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
import com.davils.kide.engine.core.presentation.window.SUB_WINDOW_SIZE
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowClosing
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowOrigin
import com.davils.kiro.application.addon.navigation.window.WindowStore
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.rememberChromeWindowState

internal const val PROJECT_WINDOW: String = "project"

internal val PROJECT_WINDOW_SIZE: DpSize = DpSize(width = 1280.dp, height = 860.dp)

internal fun projectWindow(
    home: Destination<HomeRoute, *>,
    layoutOf: (key: String) -> WorkspaceStore?,
    sizeOf: (key: String) -> WindowStore?,
    create: (key: String, window: WindowHandle) -> ProjectController,
): WindowKind<ProjectController> = windowKind(id = PROJECT_WINDOW) {
    closing = WindowClosing.Children
    origin = WindowOrigin.State
    memory = WindowMemory.Size
    store { controller -> sizeOf(controller.key) }
    start(home)
    menus(Menus.Main, Menus.Bar)
    workspace {
        edges = setOf(DockEdge.End, DockEdge.Bottom)
        isActionRowShown = false
        windowWidth = SUB_WINDOW_SIZE.width.value.toInt()
        windowHeight = SUB_WINDOW_SIZE.height.value.toInt()
        store { controller -> layoutOf(controller.key) }
    }
    controller { context ->
        val route = context.routes.filterIsInstance<HomeRoute>().first()
        create(route.project, context.window)
    }
}

@Composable
internal fun rememberProjectWindowState(isPopped: Boolean): ChromeWindowState {
    val size = SUB_WINDOW_SIZE.takeIf { isPopped } ?: PROJECT_WINDOW_SIZE
    return rememberChromeWindowState(window = rememberWindowState(size = size))
}
