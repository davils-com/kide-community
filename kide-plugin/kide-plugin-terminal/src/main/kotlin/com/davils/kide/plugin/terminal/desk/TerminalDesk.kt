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

package com.davils.kide.plugin.terminal.desk

import com.davils.kide.plugin.terminal.TerminalRoute
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.core.terminal.OpenedTerminal
import com.davils.kide.sdk.core.terminal.TerminalRequest
import com.davils.kide.sdk.core.terminal.Terminals
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.navigation.workspace.Workspace

private const val TOOL: String = "shell"

internal class TerminalDesk(private val services: Services) : Terminals {
    private val projects: Projects get() = services.service()
    private val windows: WindowRouter get() = services.service()

    override suspend fun open(project: Project, request: TerminalRequest): OpenedTerminal? {
        val window = windowOf(project)
        val opened = window?.let { opened(project, request) }
        opened?.begin()
        window?.workspace?.show()
        return opened
    }

    suspend fun turn() {
        val window = windows.focused.value
        val workspace = window?.workspace ?: return
        if (projects.of(window).current() == null) return
        val shown = workspace.shown()
        when (shown) {
            null -> workspace.show()
            is String -> workspace.change { layout -> layout.close(shown) }
        }
    }

    override fun toString(): String = "TerminalDesk"

    private suspend fun opened(project: Project, request: TerminalRequest): DeskTerminal? {
        val board = services.of(project).service<TerminalBoard>()
        val id = board.open(folder = request.folder) ?: return null
        request.name?.let { name -> board.rename(id, name) }
        val terminal = board.state.value.terminals[id]
        return terminal?.let { found -> DeskTerminal(board = board, terminal = found, request = request) }
    }

    private fun windowOf(project: Project): WindowHandle? =
        windows.windows.value.firstOrNull { window -> projects.of(window).current() == project }

    private suspend fun Workspace.show() {
        val _ = open(TerminalRoute)
        shown()?.let(dock::focus)
    }

    private fun Workspace.shown(): String? {
        val found = state.value
        val view = found.views.firstOrNull { view -> view.tool != null && view.id.endsWith(TOOL) }
        return view?.run { id.takeIf { view -> view in found.layout.shown } }
    }
}
