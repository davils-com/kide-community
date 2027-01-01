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

package com.davils.kide.plugin.terminal.window.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.davils.kide.plugin.terminal.action.TerminalActions
import com.davils.kide.plugin.terminal.board.BoardHand
import com.davils.kide.plugin.terminal.board.BoardState
import com.davils.kide.plugin.terminal.board.BoardTerminal
import com.davils.kide.plugin.terminal.board.PaneTools
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.desk.TerminalDesk
import com.davils.kide.plugin.terminal.desk.composable.LeaveQuestion
import com.davils.kide.plugin.terminal.profile.composable.label
import com.davils.kide.plugin.terminal.question.composable.QuestionDialog
import com.davils.kide.plugin.terminal.session.SessionState
import com.davils.kide.plugin.terminal.settings.OptionsStore
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.sdk.core.project.currentProject
import com.davils.kide.sdk.core.service.currentService
import com.davils.kide.sdk.core.terminal.TerminalAdditions
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutScope
import com.davils.kiro.platform.terminal.ProgressState
import com.davils.kiro.ui.components.docking.DockArea
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.DockState
import com.davils.kiro.ui.components.docking.rememberDockState
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Terminal
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
internal fun TerminalTool(desk: TerminalDesk) {
    if (currentProject() == null) {
        NoTerminal(onOpen = null)
        return
    }
    val board = currentService<TerminalBoard>()
    val store = currentService<OptionsStore>()
    val clipboard = LocalTransferClipboard.current
    val hand = remember(board, store, clipboard) { BoardHand(board = board, store = store, clipboard = clipboard) }
    val picker = LocalFilePicker.current
    val additions = currentService<TerminalAdditions>()
    val tools = remember(board, store, picker, additions) {
        PaneTools(board = board, store = store, picker = picker, additions = additions)
    }
    val scope = rememberCoroutineScope()
    val dock = rememberDockState(
        onChange = board::change,
        edges = emptySet(),
        onClose = { views -> scope.launch { hand.close(views) } },
    )
    LaunchedEffect(hand, dock) { hand.focused.collect(dock::focus) }
    LaunchedEffect(board) {
        val read = board.state.first { state -> state.isRead }
        if (read.terminals.isEmpty()) hand.open()
    }
    ShortcutScope(context = TerminalActions.Context, modifier = Modifier.fillMaxSize()) {
        TerminalKeys(hand)
        ToolKeys(tools)
        ShortcutHandler(TerminalActions.Hide) { desk.turn() }
        Board(board = board, hand = hand, tools = tools, dock = dock)
    }
    LeaveQuestion(board = board, store = store)
    NameDialog(
        isOpen = tools.renaming != null,
        title = TerminalTexts.name.terminal.text(),
        name = tools.renaming?.shownName.orEmpty(),
        onEnd = tools::renamed,
    )
    NameDialog(isOpen = tools.isNaming, title = TerminalTexts.name.layout.text(), name = "", onEnd = tools::namedLayout)
    QuestionDialog(
        question = hand.question,
        onAgree = { question ->
            hand.answered()
            val _ = scope.launch { question.agree() }
        },
        onLeave = hand::answered,
    )
}

@Composable
private fun Board(board: TerminalBoard, hand: BoardHand, tools: PaneTools, dock: DockState) {
    val state by board.state.collectAsState()
    Box(modifier = Modifier.fillMaxSize()) {
        val zoomed = state.zoomed?.let(state.terminals::get)
        when (zoomed) {
            null -> Panes(state = state, hand = hand, tools = tools, dock = dock)
            is BoardTerminal -> PaneView(pane = zoomed.pane, hand = hand, tools = tools, state = state)
        }
    }
}

@Composable
private fun Panes(state: BoardState, hand: BoardHand, tools: PaneTools, dock: DockState) {
    val scope = rememberCoroutineScope()
    DockArea(
        layout = state.layout,
        state = dock,
        modifier = Modifier.fillMaxSize(),
        empty = { if (state.isRead) NoTerminal(onOpen = { scope.launch { hand.open() } }) },
    ) { view -> itemOf(state = state, view = view, hand = hand, tools = tools) }
}

@Composable
private fun itemOf(state: BoardState, view: String, hand: BoardHand, tools: PaneTools): DockItem {
    val terminal = state.terminals[view] ?: return DockItem(title = "", content = {})
    val session by terminal.pane.session.state
        .collectAsState()
    val isRung by terminal.pane.watch.bell
        .collectAsState()
    return DockItem(
        title = terminal.name ?: session.title ?: terminal.profile.label(),
        icon = Lucide.Terminal,
        badge = badgeOf(session, isRung),
        content = { PaneView(pane = terminal.pane, hand = hand, tools = tools, state = state) },
    )
}

private fun badgeOf(session: SessionState, isRung: Boolean): String? {
    val progress = when (session.progress) {
        ProgressState.None -> null

        ProgressState.Failed -> "!"

        ProgressState.Unknown -> "…"

        ProgressState.Paused,
        ProgressState.Running,
        -> "${session.percent ?: 0} %"
    }
    return progress ?: "•".takeIf { isRung }
}
