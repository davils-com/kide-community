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
import androidx.compose.runtime.key
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.ui.components.command.CommandDialog
import com.davils.kiro.ui.components.command.CommandScope
import com.davils.kiro.ui.components.command.rememberCommandState
import com.davils.kiro.ui.core.translation.text

internal val ShowPalette: ShortcutAction =
    shortcutAction(id = "kide.palette", title = EngineTexts.project.palette.title) {
        binding(shortcut("P", KeyModifier.Primary, KeyModifier.Shift))
    }

@Composable
internal fun CommandPalette(controller: ProjectController, workspace: Workspace?, tree: MenuTree?, bar: MenuTree?) {
    val state by controller.state.collectAsState()
    val palette = rememberCommandState()
    val texts = EngineTexts.project.palette
    val runner = key(state.isPaletteShown) { rememberShortcutRunner() }
    ShortcutHandler(ShowPalette) { controller.showPalette(isShown = true) }
    val pages = tree?.let { menu -> pageEntriesOf(menu) }.orEmpty()
    val names = pages.map { page -> page.label }
    val tools = workspace?.let { found -> toolEntriesOf(found) }.orEmpty()
    val menus = listOfNotNull(tree, bar)
    val commands = runner?.let { found -> commandEntriesOf(runner = found, menus = menus) }.orEmpty()
    val further = bar?.let { menu -> barEntriesOf(menu = menu, runner = runner, pages = names) }.orEmpty()
    val groups = listOf(
        PaletteGroup(heading = texts.pages.text(), entries = pages),
        PaletteGroup(heading = texts.tools.text(), entries = tools.filterNot { tool -> tool.label in names }),
        PaletteGroup(heading = texts.commands.text(), entries = commands + further),
        PaletteGroup(
            heading = EngineTexts.settings.title.text(),
            entries = settingEntriesOf(controller = controller, isWhole = palette.query.isNotBlank()),
        ),
        PaletteGroup(heading = texts.projects.text(), entries = projectEntriesOf(controller)),
    )
    CommandDialog(
        open = state.isPaletteShown,
        onOpenChange = controller::showPalette,
        state = palette,
        placeholder = texts.placeholder.text(),
        emptyText = texts.nothing.text(),
    ) { groups.filter { group -> group.entries.isNotEmpty() }.forEach { found -> show(found) } }
}

private fun CommandScope.show(group: PaletteGroup) {
    group(heading = group.heading) {
        group.entries.forEach { entry ->
            item(
                label = entry.label,
                onSelect = entry.onSelect,
                icon = entry.icon,
                shortcut = entry.shortcut,
                detail = entry.detail,
                key = entry.key,
            )
        }
    }
}
