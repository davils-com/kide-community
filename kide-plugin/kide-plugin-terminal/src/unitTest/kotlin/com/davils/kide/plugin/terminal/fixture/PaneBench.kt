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
import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private val LONGEST = 5.seconds

internal class PaneBench(columns: Int = 20, rows: Int = 4, options: PaneOptions = usualOptions()) {
    val starter: FakeStarter = FakeStarter()
    val pane: TerminalPane = TerminalPane(sessionOf(starter)) { options }
    val selected: String? get() = pane.selecting.text
    val screen: TerminalScreen get() = pane.view.screen
    val process: FakeProcess get() = starter.processes.last()
    private val size: TerminalSize = TerminalSize(columns = columns, rows = rows)

    suspend fun start(): PaneBench {
        pane.prepare(WORK) { folder -> ProcessCommand(program = ZSH, folder = folder ?: HOME) }
        pane.session.resize(size)
        pane.fitted()
        pane.run()
        pane.refresh()
        return this
    }

    fun say(words: String): PaneBench {
        process.say(words)
        pane.refresh()
        return this
    }

    suspend fun wish(): PaneWish = withTimeout(LONGEST) { pane.wishes.first() }
}
