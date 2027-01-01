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

package com.davils.kide.engine.core.presentation.menubar

import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.presentation.window.project.ToggleMenu
import com.davils.kide.engine.core.presentation.window.project.composable.palette.ShowPalette
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kiro.application.addon.navigation.input.NavigationActions
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.MenuBuilder
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceActions
import com.davils.kiro.application.addon.shortcut.edit.EditActions
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.MutableStateFlow

private const val MOST: Int = 20

private val NEVER: LiveValue<Boolean> = MutableStateFlow(false).asLiveValue()

private fun <T : Any> LiveValue<List<T>>.orNothing(): LiveValue<List<T?>> =
    map { items -> items.ifEmpty { listOf(null) } }

private fun MenuBuilder.nothing(id: String, label: Message) {
    action(id = id, label = label, isEnabled = { _ -> NEVER }) { _ -> }
}

internal class EngineMenuBar(private val isNative: Boolean, find: () -> MenuBarSource) {
    private val source: MenuBarSource by lazy(find)

    private val texts = EngineTexts.menuBar

    fun describe(): Menu = menu(Menus.Bar) {
        group(label = texts.file, id = MenuBarSection.FileProjects.menu) { file() }
        group(label = texts.edit, id = MenuBarSection.EditHistory.menu) { edit() }
        group(label = texts.view, id = MenuBarSection.ViewLayout.menu) { view() }
        group(label = texts.navigate, id = MenuBarSection.NavigateHistory.menu) { navigate() }
        section(id = MenuBarSection.MENUS)
        group(label = texts.window, id = MenuBarSection.WindowTabs.menu) { window() }
        group(label = texts.help, id = MenuBarSection.HelpSupport.menu) { help() }
    }

    override fun toString(): String = "EngineMenuBar(native=$isNative)"

    private fun MenuBuilder.file() {
        section(id = MenuBarSection.FileProjects.id) {
            command(EngineActions.NewProject)
            command(EngineActions.OpenProject)
            group(label = texts.project.recent) {
                entries({ _ -> source.recent.orNothing() }, limit = MOST) { project -> recent(project) }
            }
            command(EngineActions.ShowProjects)
            command(EngineActions.CloseProject)
        }
        section(id = MenuBarSection.FileSettings.id) {
            if (!isNative) command(EngineActions.ShowSettings, label = texts.settings)
            command(EngineActions.ShowPlugins, label = texts.plugins)
        }
        if (isNative) return
        separator()
        command(EngineActions.Quit)
    }

    private fun MenuBuilder.recent(project: RecentProject?) {
        if (project == null) return nothing(id = "kide.recent", label = texts.project.nothing)
        val isAlone = source.recent.current().count { found -> found.name == project.name } == 1
        val label = Message.of(project.name).takeIf { isAlone }
        action(
            id = "kide.recent",
            label = label ?: texts.project.named(project = project.name, place = project.place),
            isEnabled = { _ -> source.ready },
        ) { _ -> source.open(project.path) }
    }

    private fun MenuBuilder.edit() {
        section(id = MenuBarSection.EditHistory.id) {
            command(EditActions.Undo)
            command(EditActions.Redo)
        }
        section(id = MenuBarSection.EditClipboard.id) {
            command(EditActions.Cut)
            command(EditActions.Copy)
            command(EditActions.Paste)
        }
        section(id = MenuBarSection.EditSelection.id) { command(EditActions.SelectAll) }
    }

    private fun MenuBuilder.view() {
        section(id = MenuBarSection.ViewLayout.id) {
            command(ShowPalette, label = texts.palette)
            command(ToggleMenu, label = texts.sidebar, isOn = { window -> source.isMenuOpen(window) })
        }
        section(id = MenuBarSection.ViewTools.id) {
            group(label = texts.tools) {
                entries({ window -> MenuBarTool.allOf(window).orNothing() }, limit = MOST) { tool -> tool(tool) }
            }
            command(WorkspaceActions.HideTools)
        }
    }

    private fun MenuBuilder.tool(tool: MenuBarTool?) {
        if (tool == null) return nothing(id = "kide.tool", label = texts.noTools)
        toggle(
            id = "kide.tool",
            label = tool.title,
            isOn = tool::isOpenIn,
            icon = tool.icon,
        ) { pages, isOn -> source.windowOf(pages)?.let { window -> tool.show(window = window, isOpen = isOn) } }
    }

    private fun MenuBuilder.navigate() {
        section(id = MenuBarSection.NavigateHistory.id) {
            command(NavigationActions.Back)
            command(NavigationActions.Forward)
        }
        section(id = MenuBarSection.NavigateTabs.id) {
            command(WorkspaceActions.Next)
            command(WorkspaceActions.Previous)
        }
    }

    private fun MenuBuilder.window() {
        section(id = MenuBarSection.WindowTabs.id) {
            command(WorkspaceActions.Close)
            command(WorkspaceActions.Beside)
            command(WorkspaceActions.Below)
            command(WorkspaceActions.Detach)
            command(WorkspaceActions.Attach)
        }
        section(id = MenuBarSection.WindowProjects.id) {
            group(label = texts.projects) {
                entries({ _ -> source.projects.orNothing() }, limit = MOST) { project -> open(project) }
            }
        }
    }

    private fun MenuBuilder.open(project: Project?) {
        if (project == null) return nothing(id = "kide.window", label = texts.noProjects)
        choice(
            id = "kide.window",
            label = Message.of(project.name),
            isSelected = { window -> source.projectOf(window).map { key -> key == project.key } },
        ) { _ -> source.focus(project.key) }
    }

    private fun MenuBuilder.help() {
        section(id = MenuBarSection.HelpSupport.id) { command(EngineActions.ShowLog, label = texts.log) }
        section(id = MenuBarSection.HelpAbout.id) { if (!isNative) command(EngineActions.ShowAbout) }
    }
}
