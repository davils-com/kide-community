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

package com.davils.kide.engine.core.presentation.window.project.composable.sidebar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kiro.ui.components.sidebar.SidebarState
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNot
import kotlin.math.roundToInt

@Composable
internal fun rememberMenuState(controller: ProjectController): SidebarState {
    val state by controller.state.collectAsState()
    val sidebar = remember(controller) {
        SidebarState(isInitiallyOpen = state.isMenuOpen, initialWidth = state.menu.width?.dp)
    }
    LaunchedEffect(sidebar, state.isMenuOpen) { sidebar.show(state.isMenuOpen) }
    LaunchedEffect(sidebar) {
        val opens = snapshotFlow { sidebar.isOpen }
        opens.drop(count = 1).collect(controller::openMenu)
    }
    LaunchedEffect(sidebar) {
        val sizes = snapshotFlow { sidebar.isDragged to sidebar.width }
        val settled = sizes.drop(count = 1).filterNot { [isDragged] -> isDragged }
        settled.collect { [_, width] -> controller.resizeMenu(width?.run { value.roundToInt() }) }
    }
    return sidebar
}
