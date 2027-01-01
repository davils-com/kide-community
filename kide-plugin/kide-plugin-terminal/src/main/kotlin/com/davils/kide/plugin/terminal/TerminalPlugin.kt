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

package com.davils.kide.plugin.terminal

import com.davils.kide.plugin.terminal.action.TerminalActions
import com.davils.kide.plugin.terminal.board.record.boardDefinition
import com.davils.kide.plugin.terminal.desk.TerminalDesk
import com.davils.kide.plugin.terminal.settings.TerminalOptions
import com.davils.kide.plugin.terminal.settings.terminalFields
import com.davils.kide.plugin.terminal.settings.terminalOptions
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.plugin.terminal.window.composable.TerminalButtons
import com.davils.kide.plugin.terminal.window.composable.TerminalTool
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.menu.IconKey

private val ICON: IconKey = IconKey("terminal")

internal class TerminalPlugin(host: TerminalHost = TerminalHost()) : Plugin<TerminalDesk>({
    val settings = settings(
        definition = terminalOptions,
        defaults = TerminalOptions(),
        title = TerminalTexts.title,
        icon = ICON,
    ) { terminalFields() }
    val memory = state(boardDefinition)
    services { terminalServices(host = host, settings = settings, memory = memory) }
    start { TerminalDesk(this) }
    terminals { offer { services -> TerminalDesk(services) } }
    shortcut(TerminalActions.Show) { desk -> desk.turn() }
    val _ = toolWindow(
        route = TerminalRoute,
        id = "shell",
        title = TerminalTexts.title,
        icon = ICON,
        place = ToolWindowPlace.BottomOnly,
        actions = { _ -> TerminalButtons() },
    ) { desk -> TerminalTool(desk) }
})
