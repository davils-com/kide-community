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

package com.davils.kide.plugin.terminal.board

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kide.plugin.terminal.board.record.LayoutRecord
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.profile.ProfileChoice
import com.davils.kide.plugin.terminal.question.Question
import com.davils.kide.plugin.terminal.settings.ClipboardChoice
import com.davils.kide.plugin.terminal.settings.OptionsStore
import com.davils.kiro.platform.terminal.input.TerminalPaste
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.transfer.clipboard.TransferClipboard
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

@Stable
internal class BoardHand(
    private val board: TerminalBoard,
    private val store: OptionsStore,
    private val clipboard: TransferClipboard,
) {
    private val wanted: Channel<String> = Channel(Channel.CONFLATED)
    private val current: BoardTerminal? get() = board.state.value.current

    val focused: Flow<String> = wanted.receiveAsFlow()

    var question: Question? by mutableStateOf(null)
        private set

    fun answered() {
        question = null
    }

    suspend fun open(choice: ProfileChoice? = null, side: DockSide? = null) {
        board.open(choice = choice, side = side)?.let(::focus)
    }

    suspend fun close(ids: List<String>? = null) {
        val closing = ids ?: listOfNotNull(current?.id)
        ending(closing) { board.close(closing) }
    }

    suspend fun arrange(layout: LayoutRecord) {
        val state = board.state.value
        ending(state.terminals.keys.toList()) { board.arrange(layout) }
    }

    fun refocus() {
        val terminal = current ?: return
        focus(terminal.id)
    }

    private suspend fun ending(closing: List<String>, end: suspend () -> Unit) {
        val terminals = board.state.value.terminals
        val programs = closing.mapNotNull(terminals::get).mapNotNull { terminal -> terminal.pane.session.running }
        val isAsked = store.options.value.isCloseAsked && programs.isNotEmpty()
        when (isAsked) {
            true -> question = Question.Close(programs = programs.distinct(), agree = end)
            false -> end()
        }
    }

    fun turn(steps: Int) {
        val state = board.state.value
        val views = state.layout.views
        val place = views.indexOf(state.current?.id)
        if (place < 0) return
        val next = views[(place + steps).mod(views.size)]
        board.show(next)
        focus(next)
    }

    fun zoom() {
        board.zoom()
    }

    suspend fun copy() {
        val pane = current?.pane ?: return
        pane.selecting.text?.let { text -> write(text) }
    }

    suspend fun paste(pane: TerminalPane? = current?.pane) {
        val target = pane ?: return
        val content = clipboard.read(setOf(TransferKind.Text)).getOrNull()
        val paste = TerminalPaste(content?.text ?: return)
        val isAsked = store.options.value.isPasteAsked && paste.lines > 1
        when (isAsked) {
            true -> question = Question.Paste(paste) { target.paste(paste) }
            false -> target.paste(paste)
        }
    }

    suspend fun take(text: String) {
        if (question != null) return
        when (store.options.value.clipboard) {
            ClipboardChoice.Ask -> question = Question.Take(text) { write(text) }
            ClipboardChoice.Allow -> write(text)
            ClipboardChoice.Forbid -> Unit
        }
    }

    suspend fun write(text: String) {
        val _ = clipboard.write(transferContent { text(text) })
    }

    fun selectAll() {
        val pane = current?.pane ?: return
        pane.selecting.all()
        pane.mark()
    }

    fun clear() {
        val pane = current?.pane ?: return
        pane.clear()
    }

    fun page(pages: Int) {
        val pane = current?.pane ?: return
        val screen = pane.view.screen
        pane.scrollTo(screen.top + pages * (screen.lines.size - 1).coerceAtLeast(1))
    }

    fun scroll(isTop: Boolean) {
        val pane = current?.pane ?: return
        val screen = pane.view.screen
        pane.scrollTo(screen.first.takeIf { isTop } ?: screen.bottom)
    }

    fun turnCommand(isBack: Boolean) {
        val pane = current?.pane ?: return
        pane.commands.turn(isBack)
    }

    fun selectOutput() {
        val pane = current?.pane ?: return
        pane.commands.selectOutput()
    }

    suspend fun enlarge(steps: Int) {
        store.enlarge(steps)
    }

    suspend fun resetSize() {
        store.resetSize()
    }

    private fun focus(id: String) {
        val _ = wanted.trySend(id)
    }
}
