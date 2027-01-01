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

package com.davils.kide.plugin.terminal.search

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kide.plugin.terminal.session.TerminalSession
import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.search.TerminalQuery
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

private const val STEP: Int = 2_000

private const val MOST: Int = 10_000

@Stable
internal class PaneSearch(
    private val session: TerminalSession,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val asked: MutableStateFlow<TerminalQuery?> = MutableStateFlow(null)
    private var answered: TerminalQuery? = null

    val query: StateFlow<TerminalQuery?> = asked.asStateFlow()

    var ranges: List<TerminalRange> by mutableStateOf(emptyList())
        private set

    var current: TerminalRange? by mutableStateOf(null)
        private set

    val place: Int get() = ranges.indexOf(current) + 1

    fun look(query: TerminalQuery?) {
        asked.value = query
        if (query == null) show(emptyList(), null)
    }

    suspend fun find(query: TerminalQuery, line: Long): Boolean {
        val found = withContext(dispatcher) { placesOf(query) }
        if (asked.value != query) return false
        val isNew = query != answered
        val kept = current?.takeIf { range -> !isNew && range in found }
        val near = found.lastOrNull { range -> range.start.line <= line } ?: found.firstOrNull()
        show(found, kept ?: near)
        answered = query
        return isNew && current != null
    }

    fun turn(steps: Int): TerminalRange? {
        if (ranges.isEmpty()) return null
        current = ranges[(ranges.indexOf(current) + steps).mod(ranges.size)]
        return current
    }

    override fun toString(): String = "PaneSearch(found=${ranges.size})"

    private suspend fun placesOf(query: TerminalQuery): List<TerminalRange> {
        val whole = session.read(Terminal::all)
        val first = whole.start.line
        val found = ArrayDeque<TerminalRange>()
        var end = whole.end.line
        while (end >= first && found.size < MOST) {
            yield()
            val start = maxOf(a = first, b = end - STEP + 1)
            found.addAll(0, session.read { terminal -> terminal.search(query = query, lines = start..end) })
            end = start - 1
        }
        return found.distinct().takeLast(MOST)
    }

    private fun show(found: List<TerminalRange>, range: TerminalRange?) {
        if (found.isEmpty()) answered = null
        ranges = found
        current = range
    }
}
