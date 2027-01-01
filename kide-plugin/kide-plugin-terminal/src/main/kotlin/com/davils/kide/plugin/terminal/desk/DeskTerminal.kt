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

import com.davils.kide.plugin.terminal.board.BoardTerminal
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.session.SessionState
import com.davils.kide.plugin.terminal.session.SessionStatus
import com.davils.kide.sdk.core.terminal.OpenedTerminal
import com.davils.kide.sdk.core.terminal.TerminalRequest
import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.input.InputWriter
import com.davils.kiro.platform.terminal.input.TerminalPaste
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val ENTER: String = "\r"

private val QUIET: Duration = 300.milliseconds

private val LONGEST: Duration = 5.seconds

internal class DeskTerminal(
    private val board: TerminalBoard,
    private val terminal: BoardTerminal,
    private val request: TerminalRequest,
) : OpenedTerminal {
    private val ended: CompletableDeferred<Int?> = CompletableDeferred()
    private val pane = terminal.pane
    private val session = pane.session

    fun begin() {
        val job = board.launch { ended.complete(watch(this)) }
        val _ = job.invokeOnCompletion { _ -> ended.complete(null) }
    }

    override suspend fun end(): Int? = ended.await()

    override suspend fun close() {
        board.close(listOf(terminal.id))
    }

    override fun toString(): String = "DeskTerminal(${terminal.id})"

    private suspend fun watch(scope: CoroutineScope): Int? {
        val command = request.command
        val over = session.state.filter { state -> state.isOver }.map { state -> state.codeFor(command) }
        val gone = board.state.filter { state -> terminal.id !in state.terminals }
        val closed = gone.map { _ -> session.state.value.codeFor(command) }
        val done = session.news
            .onSubscription { command?.let { text -> scope.launch { type(text) } } }
            .filterIsInstance<TerminalEvent.CommandEnded>()
        val codes = listOf(over, closed) + listOfNotNull(done.codes().takeIf { command != null })
        return codes.merge().first()
    }

    private fun Flow<TerminalEvent.CommandEnded>.codes(): Flow<Int?> = map { event -> event.exitCode }

    private fun SessionState.codeFor(command: String?): Int? {
        val end = status as? SessionStatus.Ended
        return end?.run { code.takeIf { command == null } }
    }

    @OptIn(FlowPreview::class)
    private suspend fun type(command: String) {
        val _ = session.state.first { state -> state.isRunning }
        val before = session.changes.value
        val _ = withTimeoutOrNull(LONGEST) {
            val told = session.changes.filter { count -> count > before }
            told.debounce(QUIET).first()
        }
        val writer = InputWriter(pane.modes)
        pane.send(writer.paste(TerminalPaste(command)))
        if (request.isStarted) pane.send(ENTER)
    }
}
