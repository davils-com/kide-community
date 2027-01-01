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

package com.davils.kide.plugin.terminal.session

import com.davils.kide.plugin.terminal.save.Recorder
import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.ProcessProblem
import com.davils.kiro.platform.terminal.process.ProcessStart
import com.davils.kiro.platform.terminal.process.ProcessStarter
import com.davils.kiro.platform.terminal.process.TerminalProcess
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.shell.ShellKind
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.info
import com.davils.kore.kheck.warn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private const val MOST_EVENTS: Int = 256

internal class TerminalSession(
    private val starter: ProcessStarter,
    private val facts: HostFacts,
    settings: TerminalSettings,
    palette: TerminalPalette,
    private val log: Logger,
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val screen = ReentrantLock(true)
    private val turn = Mutex()
    private val terminal = Terminal(settings = settings, palette = palette)
    private val shared: MutableStateFlow<SessionState> = MutableStateFlow(SessionState())
    private val changed: MutableStateFlow<Long> = MutableStateFlow(0)
    private val told: Channel<TerminalEvent> =
        Channel(capacity = MOST_EVENTS, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private val spread: MutableSharedFlow<TerminalEvent> =
        MutableSharedFlow(extraBufferCapacity = MOST_EVENTS, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    @Volatile
    private var process: TerminalProcess? = null

    val state: StateFlow<SessionState> = shared.asStateFlow()

    val changes: StateFlow<Long> = changed.asStateFlow()

    val events: Flow<TerminalEvent> = told.receiveAsFlow()
    val news: SharedFlow<TerminalEvent> = spread.asSharedFlow()
    val recorder: Recorder = Recorder()

    val running: String? get() = process?.running

    suspend fun start(command: suspend () -> ProcessCommand?) {
        turn.withLock {
            if (shared.value.isRunning) return
            val isAgain = shared.value.isOver
            if (isAgain) change(Terminal::reset)
            withContext(dispatcher) { begin(command()) }
        }
    }

    fun <R> read(block: (Terminal) -> R): R = screen.withLock { block(terminal) }

    fun <R> change(block: (Terminal) -> R): R {
        val result = screen.withLock {
            val found = block(terminal)
            answer()
            found
        }
        changed.update(Long::inc)
        return result
    }

    fun resize(size: TerminalSize) {
        change { terminal -> terminal.resize(size) }
        process?.resize(size)
        recorder.resize(size)
    }

    fun write(text: String): Boolean {
        val bytes = text.encodeToByteArray()
        return process?.write(bytes) == true
    }

    suspend fun close() {
        turn.withLock { process?.stop() }
    }

    override fun toString(): String = "TerminalSession(${shared.value})"

    private fun begin(command: ProcessCommand?) {
        if (command == null) {
            fail(ProcessProblem.NoProgram)
            return
        }
        val size = read(Terminal::size)
        val started = starter.start(command = command, size = size, output = ::receive)
        when (started) {
            is ProcessStart.Failed -> fail(started.problem)
            is ProcessStart.Started -> follow(command, started.process)
        }
    }

    private fun follow(command: ProcessCommand, started: TerminalProcess) {
        process = started
        shared.update { state -> state.copy(status = SessionStatus.Running, folder = command.folder) }
        change { _ -> started.resize(terminal.size) }
        val kind = ShellKind.of(command.program)
        log.info { "A terminal with $kind started" }
        val since = TimeSource.Monotonic.markNow()
        val _ = scope.launch { await(started, kind, since) }
    }

    private suspend fun await(started: TerminalProcess, kind: ShellKind, since: TimeMark) {
        val code = started.end()
        process = null
        shared.update { state -> SessionState(status = SessionStatus.Ended(code), folder = state.folder) }
        changed.update(Long::inc)
        log.info { "A terminal with $kind ended after ${since.elapsedNow().inWholeSeconds} s with $code" }
    }

    private fun fail(problem: ProcessProblem) {
        log.warn { "A terminal did not start: $problem" }
        shared.update { state -> state.copy(status = SessionStatus.Failed(problem)) }
    }

    private fun receive(bytes: ByteArray, count: Int) {
        recorder.take(bytes, count)
        val events = screen.withLock {
            val fed = isolated { terminal.feed(bytes = bytes, to = count) }
            if (fed.isFailure) log.warn { "A terminal skipped an output it cannot show" }
            answer()
            terminal.takeEvents()
        }
        events.forEach { event ->
            shared.update { state -> state.after(event, facts) }
            val _ = told.trySend(event)
            val _ = spread.tryEmit(event)
        }
        changed.update(Long::inc)
    }

    private fun answer() {
        val target = process ?: return
        val reply = terminal.takeReplies()
        if (reply.isNotEmpty()) target.write(reply.encodeToByteArray())
    }
}
