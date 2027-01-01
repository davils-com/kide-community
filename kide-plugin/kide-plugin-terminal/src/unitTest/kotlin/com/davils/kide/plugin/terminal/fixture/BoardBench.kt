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

import com.davils.kide.plugin.terminal.board.BoardHand
import com.davils.kide.plugin.terminal.board.BoardState
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.desk.TerminalDesk
import com.davils.kide.plugin.terminal.profile.Profiles
import com.davils.kide.plugin.terminal.settings.OptionsStore
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.core.terminal.Terminals
import com.davils.kide.sdk.testing.PluginTest
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

private val LONGEST = 5.seconds

internal class BoardBench(
    val starter: FakeStarter,
    private val test: PluginTest<TerminalDesk>,
    val project: Project,
) {
    val board: TerminalBoard = test.services.of(project).service()
    val store: OptionsStore = test.services.service()
    val profiles: Profiles = test.services.service()
    val clipboard: TransferClipboardMock = TransferClipboardMock()
    val hand: BoardHand = BoardHand(board = board, store = store, clipboard = clipboard)
    val terminals: Terminals = test.services.service()
    val desk: TerminalDesk = test.state
    val notices: List<Notice> get() = test.notices.value
    val state: BoardState get() = board.state.value

    suspend fun run(id: String?): FakeProcess {
        val pane = checkNotNull(state.terminals[id]).pane
        pane.fitted()
        pane.run()
        return starter.processes.last()
    }

    fun shownTools(): Int {
        val [window] = test.navigation.windows
        val workspace = window.workspace
        return workspace?.run { state.value.layout.shown.size } ?: 0
    }

    suspend fun eventually(check: suspend () -> Unit) {
        eventually(LONGEST) { check() }
    }

    suspend fun awaitCount(count: Int) {
        eventually { state.terminals.size shouldBe count }
    }
}
