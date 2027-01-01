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

package com.davils.kide.plugin.terminal.watch

import com.davils.kide.plugin.terminal.session.TerminalSession
import com.davils.kiro.platform.terminal.TerminalEvent
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private val QUIET = 10.seconds

private val PAUSE = 2.seconds

private const val LONGEST: Int = 200

@OptIn(FlowPreview::class)
internal class PaneWatch(
    private val session: TerminalSession,
    private val patience: () -> Duration?,
    private val quiet: Duration = QUIET,
    private val time: TimeSource = TimeSource.Monotonic,
) {
    private val rung: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val chosen: MutableStateFlow<WatchMode> = MutableStateFlow(WatchMode.None)
    private var told: TimeMark? = null

    @Volatile
    private var isSeen: Boolean = false

    val bell: StateFlow<Boolean> = rung.asStateFlow()
    val mode: StateFlow<WatchMode> = chosen.asStateFlow()

    fun see(isSeen: Boolean) {
        this.isSeen = isSeen
        if (isSeen) rung.value = false
    }

    fun choose(mode: WatchMode) {
        chosen.value = mode
    }

    suspend fun run(tell: (PaneNews) -> Unit) {
        coroutineScope {
            val _ = launch { session.news.collect { event -> newsOf(event)?.let(tell) } }
            chosen.collectLatest { mode -> watch(mode, tell) }
        }
    }

    private suspend fun watch(mode: WatchMode, tell: (PaneNews) -> Unit) {
        val changes = session.changes.drop(1)
        val awaited = changes.takeIf { mode == WatchMode.Activity } ?: changes.debounce(quiet)
        if (mode == WatchMode.None) return
        val _ = awaited.first { _ -> !isSeen }
        tell(PaneNews.Active.takeIf { mode == WatchMode.Activity } ?: PaneNews.Silent)
        chosen.value = WatchMode.None
    }

    private fun newsOf(event: TerminalEvent): PaneNews? {
        if (isSeen) return null
        if (event is TerminalEvent.Bell) rung.value = true
        return when (event) {
            is TerminalEvent.CommandEnded -> endOf(event)

            is TerminalEvent.Notification -> wordsOf(event)

            is TerminalEvent.Bell,
            is TerminalEvent.Clipboard,
            is TerminalEvent.CommandStarted,
            is TerminalEvent.Folder,
            is TerminalEvent.Pointer,
            is TerminalEvent.Progress,
            is TerminalEvent.Title,
            -> null
        }
    }

    private fun endOf(event: TerminalEvent.CommandEnded): PaneNews? {
        val least = patience() ?: return null
        val duration = event.millis.milliseconds
        return PaneNews.Ended(code = event.exitCode ?: 0, duration = duration).takeIf { duration >= least }
    }

    private fun wordsOf(event: TerminalEvent.Notification): PaneNews? {
        val isEarly = told?.let { mark -> mark.elapsedNow() < PAUSE } == true
        if (isEarly) return null
        told = time.markNow()
        return PaneNews.Told(title = event.title.take(LONGEST), text = event.body.take(LONGEST))
    }
}
