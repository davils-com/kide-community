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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kide.engine.core.presentation.window.project.composable.MissingNotice
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.project.ProjectContent
import com.davils.kiro.application.addon.navigation.shell.PlainShell
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.shell.shellStyle
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kide.sdk.core.project.Project as SharedProject

internal object ProjectShell : Shell {
    private val plain: Shell = PlainShell()

    @Composable
    override fun ShellScope.Content() {
        val scope = this
        val controller = window.controllerOf(window.kind) as? ProjectController
        val project = controller?.run { state.collectAsState().value.project }
        if (project == null) return with(plain) { scope.Content() }
        ProjectContent(SharedProject(name = project.name, root = project.root)) {
            Column(modifier = Modifier.fillMaxSize().background(shellStyle().background)) {
                MissingNotice(controller)
                Box(modifier = Modifier.weight(1f), propagateMinConstraints = true) { scope.Pages(plain) }
            }
        }
    }

    override fun toString(): String = "ProjectShell"
}

@Composable
private fun ShellScope.Pages(plain: Shell) {
    val scope = this
    val tree = menu(Menus.Main)
    val nodes = tree?.run { nodes.collectAsState().value }.orEmpty()
    if (tree == null || nodes.isEmpty()) return with(plain) { scope.Content() }
    val state = remember { SidebarState() }
    SidebarProvider(state = state, modifier = Modifier.background(shellStyle().background)) {
        MenuSidebar(menu = tree, modifier = Modifier.focusRegion(), collapsible = SidebarCollapsible.Icon)
        SidebarInset { Outlet(modifier = Modifier.fillMaxWidth().weight(1f).focusRegion()) }
    }
}
