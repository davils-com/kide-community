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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.composable.frame.LocalIsFramed
import com.davils.kide.engine.core.presentation.window.project.composable.LocalHasPages
import com.davils.kide.engine.core.presentation.window.project.composable.MissingNotice
import com.davils.kide.engine.core.presentation.window.project.composable.palette.CommandPalette
import com.davils.kide.engine.core.presentation.window.project.composable.sidebar.ProjectSidebar
import com.davils.kide.engine.core.presentation.window.project.composable.sidebar.rememberMenuState
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.project.ProjectContent
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.shell.PlainShell
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.shell.shellStyle
import com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceArea
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kide.sdk.core.project.Project as SharedProject

private val WIDE: Dp = 800.dp

internal val ToggleMenu: ShortcutAction =
    shortcutAction(id = "kide.project.menu", title = EngineTexts.project.sidebar.toggle) {
        binding(shortcut("1", KeyModifier.Alt))
    }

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
                scope.Surface(controller)
            }
        }
    }

    override fun toString(): String = "ProjectShell"
}

@Composable
private fun ShellScope.Surface(controller: ProjectController) {
    val scope = this
    if (window.part != null) return CompositionLocalProvider(LocalIsFramed provides false) { scope.WorkspaceArea() }
    val tree = menu(Menus.Main)
    val nodes = tree?.run { nodes.collectAsState().value }.orEmpty()
    MissingNotice(controller)
    BoxWithConstraints {
        val isWide = maxWidth >= WIDE
        LaunchedEffect(isWide) { controller.fit(isWide) }
        CompositionLocalProvider(LocalHasPages provides nodes.isNotEmpty()) {
            scope.Workplace(controller = controller, tree = tree, nodes = nodes)
        }
    }
    CommandPalette(
        controller = controller,
        workspace = window.workspace,
        tree = tree,
        bar = menu(Menus.Bar),
    )
}

@Composable
private fun ShellScope.Workplace(controller: ProjectController, tree: MenuTree?, nodes: List<MenuNode>) {
    val scope = this
    ShortcutHandler(ToggleMenu) { controller.toggleMenu() }
    val sidebar = rememberMenuState(controller)
    SidebarProvider(state = sidebar, isShortcutEnabled = false) {
        scope.WorkspaceArea(
            modifier = Modifier.weight(1f),
            sidebar = tree?.takeIf { nodes.isNotEmpty() }?.let { menu ->
                {
                    ProjectSidebar(
                        menu = menu,
                        nodes = nodes,
                        isOpen = sidebar.isOpen,
                        onSearch = { controller.openMenu(isOpen = true) },
                    )
                }
            },
        )
    }
}
