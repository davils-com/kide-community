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
import com.davils.kide.engine.core.presentation.menubar.EngineActions
import com.davils.kide.engine.core.presentation.window.project.composable.menuHitsOf
import com.davils.kide.engine.core.presentation.window.project.composable.sidebar.take
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.application.addon.shortcut.dispatch.shortcutTextOf
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHit
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Settings
import kotlinx.coroutines.launch

private const val WAY: String = " / "

private const val OWN: String = "kide."

private val LISTED: Set<ShortcutAction> = setOf(ShowPalette, EngineActions.ShowPlugins, EngineActions.ShowLog)

private fun List<MenuNode>.flattened(): List<MenuNode> = flatMap { node ->
    val children = (node as? MenuNode.Group)?.children.orEmpty()
    listOf(node) + children.flattened()
}

private fun List<MenuNode>.openings(): Map<String, ShortcutAction> {
    val items = flattened().filterIsInstance<MenuNode.Item>()
    return items.mapNotNull { item -> item.shortcut?.let { action -> item.id to action } }.toMap()
}

private fun MenuNode.isMissingIn(known: Set<String>): Boolean = when (this) {
    is MenuNode.Action -> !name.startsWith(OWN) && name !in known
    is MenuNode.Item -> route != null
    is MenuNode.Command, is MenuNode.Group, is MenuNode.Separator -> false
}

@Composable
internal fun pageEntriesOf(menu: MenuTree): List<PaletteEntry> {
    val nodes by menu.nodes.collectAsState()
    return entriesOf(menu = menu, hits = menuHitsOf(nodes), openings = nodes.openings())
}

@Composable
internal fun barEntriesOf(menu: MenuTree, runner: ShortcutRunner?, pages: List<String>): List<PaletteEntry> {
    val nodes by menu.nodes.collectAsState()
    val actions = runner?.actions.orEmpty()
    val known = actions.map { action -> action.id }.toSet()
    val missing = nodes.flattened().filter { node -> node.isMissingIn(known) }
    val ids = missing.map { node -> node.id }.toSet()
    val items = missing.filterIsInstance<MenuNode.Item>().map { item -> item.id }
    val hits = menuHitsOf(nodes).filter { hit -> hit.value in ids }
    val further = hits.filterNot { hit -> hit.value in items && hit.label in pages }
    return entriesOf(menu = menu, hits = further, openings = nodes.openings())
}

@Composable
private fun entriesOf(
    menu: MenuTree,
    hits: List<SidebarSearchHit<String>>,
    openings: Map<String, ShortcutAction>,
): List<PaletteEntry> {
    val scope = rememberCoroutineScope()
    return hits.map { hit ->
        PaletteEntry(
            key = "${menu.key.id} ${hit.value}",
            label = hit.label,
            detail = hit.path.joinToString(WAY).ifEmpty { null },
            icon = hit.icon,
            shortcut = openings[hit.value]?.let { action -> shortcutTextOf(action) },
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
private fun openingsOf(menu: MenuTree): List<String> {
    val nodes by menu.nodes.collectAsState()
    return nodes.openings().values.map { action -> action.id }
}

@Composable
internal fun commandEntriesOf(runner: ShortcutRunner, menus: List<MenuTree>): List<PaletteEntry> {
    val opening = menus.flatMap { menu -> openingsOf(menu) }
    val actions = runner.actions.filter { action -> action !in LISTED && action.id !in opening }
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
