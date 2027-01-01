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

package com.davils.kide.plugin.terminal.pane

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kide.plugin.terminal.session.TerminalSession
import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange

private const val WORD: Int = 2

internal class Selecting(private val session: TerminalSession) {
    private var anchor: TerminalRange? = null
    private var clicks: Int = 1
    private var isBlock: Boolean = false

    var range: TerminalRange? by mutableStateOf(null)
        private set

    val text: String? get() = range?.let { found -> session.read { terminal -> terminal.text(found) } }

    fun begin(place: TerminalPlace, edge: TerminalPlace, clicks: Int, isBlock: Boolean) {
        this.clicks = clicks
        this.isBlock = isBlock
        val first = unitAt(place, edge)
        anchor = first
        range = first.takeUnless(TerminalRange::isEmpty)
    }

    fun extend(place: TerminalPlace, edge: TerminalPlace) {
        val first = anchor ?: range ?: TerminalRange.of(from = edge, to = edge)
        val next = unitAt(place, edge)
        val isBackwards = next.start < first.start
        val from = first.end.takeIf { isBackwards } ?: first.start
        val to = next.start.takeIf { isBackwards } ?: maxOf(
            a = next.end,
            b = first.end.takeIf { clicks > 1 } ?: next.end,
        )
        anchor = first
        range = TerminalRange.of(from = from, to = to, isBlock = isBlock).takeUnless(TerminalRange::isEmpty)
    }

    fun take(range: TerminalRange?) {
        anchor = range
        this.range = range?.takeUnless(TerminalRange::isEmpty)
    }

    fun all() {
        take(session.read(Terminal::all))
    }

    private fun unitAt(place: TerminalPlace, edge: TerminalPlace): TerminalRange {
        val point = TerminalRange.of(from = edge, to = edge, isBlock = isBlock)
        if (clicks < WORD) return point
        return session.read { terminal ->
            val whole = terminal.lineOf(place).takeIf { clicks > WORD }
            whole ?: terminal.wordAt(place) ?: point
        }
    }
}
