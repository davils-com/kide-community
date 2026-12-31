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

package com.davils.kide.engine.core.presentation.window.project.composable.palette

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.davils.kide.engine.core.presentation.window.project.composable.menuHitsOf
import com.davils.kide.engine.core.presentation.window.project.composable.sidebar.take
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.application.addon.shortcut.dispatch.shortcutTextOf
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Settings
import kotlinx.coroutines.launch

private const val WAY: String = " / "

@Composable
internal fun pageEntriesOf(menu: MenuTree): List<PaletteEntry> {
    val scope = rememberCoroutineScope()
    val nodes by menu.nodes.collectAsState()
    return menuHitsOf(nodes).map { hit ->
        PaletteEntry(
            key = hit.value,
            label = hit.label,
            detail = hit.path.joinToString(WAY).ifEmpty { null },
            icon = hit.icon,
            onSelect = { val _ = scope.launch { menu.take(hit.value) } },
        )
    }
}

@Composable
internal fun toolEntriesOf(workspace: Workspace): List<PaletteEntry> {
    val state by workspace.state.collectAsState()
    return state.views.mapNotNull { view -> toolEntryOf(workspace = workspace, view = view) }
}

@Composable
private fun toolEntryOf(workspace: Workspace, view: WorkspaceView): PaletteEntry? {
    val tool = view.tool ?: return null
    val title by view.title.collectAsState()
    return PaletteEntry(
        key = view.id,
        label = title.text(),
        icon = tool.icon?.let(IconResolver.Lucide::resolve),
        onSelect = {
            val _ = workspace.change { layout -> layout.open(view.id) }
            workspace.dock.focus(view.id)
        },
    )
}

@Composable
internal fun commandEntriesOf(runner: ShortcutRunner): List<PaletteEntry> {
    val actions = runner.actions.filter { action -> action != ShowPalette }
    return actions.map { action ->
        PaletteEntry(
            key = action.id,
            label = action.title.text(),
            shortcut = shortcutTextOf(action),
            onSelect = { val _ = runner.run(action) },
        )
    }
}

@Composable
internal fun settingEntriesOf(controller: ProjectController, isWhole: Boolean): List<PaletteEntry> {
    val state by controller.state.collectAsState()
    val titles = state.headings.filter { heading -> heading.isTitle }.associate { found -> found.route to found.text }
    val shown = state.headings.filter { heading -> isWhole || heading.isTitle }
    return shown.map { heading ->
        PaletteEntry(
            key = "${heading.route} ${heading.text}",
            label = heading.text,
            detail = titles[heading.route].takeUnless { heading.isTitle },
            icon = Lucide.Settings,
            onSelect = { controller.openSettings(heading.route) },
        )
    }
}

@Composable
internal fun projectEntriesOf(controller: ProjectController): List<PaletteEntry> {
    val state by controller.state.collectAsState()
    return state.others.map { project ->
        PaletteEntry(
            key = project.path,
            label = project.name,
            detail = project.place,
            icon = Lucide.FolderOpen,
            onSelect = { controller.openProject(project.path) },
        )
    }
}
