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

package com.davils.kide.plugin.terminal.fixture

import com.davils.kide.plugin.terminal.pane.PaneOptions
import com.davils.kide.plugin.terminal.session.TerminalSession
import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.ProcessStarter
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

internal val COMMAND: ProcessCommand = ProcessCommand(program = ZSH, folder = WORK)

internal fun sessionOf(starter: ProcessStarter, log: Logger = Logger.None): TerminalSession = TerminalSession(
    starter = starter,
    facts = factsOf(),
    settings = TerminalSettings(),
    palette = TerminalPalette.Dark,
    log = log,
    scope = CoroutineScope(Job()),
)

internal suspend fun paneOf(
    text: String,
    columns: Int = 20,
    rows: Int = 4,
    options: PaneOptions = usualOptions(),
): PaneBench {
    val bench = PaneBench(columns = columns, rows = rows, options = options)
    return bench.start().say(text)
}

internal fun usualOptions(
    isMac: Boolean = false,
    isOptionAlt: Boolean = false,
    isCopiedOnSelect: Boolean = false,
): PaneOptions = PaneOptions(isMac = isMac, isOptionAlt = isOptionAlt, isCopiedOnSelect = isCopiedOnSelect)
