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

package com.davils.kide.plugin.terminal.mode

import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import com.davils.kiro.ui.terminal.screen.TerminalScreen

internal class MarkMode(private val pane: TerminalPane, private var place: TerminalPlace) : KeyMode {
    private val session = pane.session
    private var anchor: TerminalPlace? = null
    private var isBlock: Boolean = false

    override fun marksOn(screen: TerminalScreen): List<ScreenMark> {
        val row = (place.line - screen.top).toInt()
        val mark = ScreenMark(row = row, columns = place.column..place.column, kind = ScreenMarkKind.CurrentMatch)
        return listOf(mark).filter { row in screen.lines.indices }
    }

    override fun take(key: ModeKey) {
        val move = MarkMove.of(key)
        when {
            move != null -> go(to = placeAfter(move))
            key.sign in MARKS -> turn(isRectangle = false)
            key.sign == RECTANGLE -> turn(isRectangle = true)
            key.key == TerminalKey.Enter || key.sign == COPY -> copy()
            key.key == TerminalKey.Escape || key.sign == QUIT -> pane.steer(null)
        }
    }

    override fun leave() {
        pane.selecting.take(null)
    }

    private fun turn(isRectangle: Boolean) {
        val isOver = anchor != null && isBlock == isRectangle
        anchor = (anchor ?: place).takeUnless { isOver }
        isBlock = isRectangle
        show()
    }

    private fun copy() {
        val text = pane.selecting.text ?: session.read { terminal -> terminal.text(terminal.lineOf(place)) }
        pane.wish(PaneWish.Copy(text))
        pane.steer(null)
    }

    private fun go(to: TerminalPlace) {
        val isOther = to.line != place.line
        place = to
        if (isOther) pane.tell(session.read { terminal -> terminal.text(terminal.lineOf(to)) })
        pane.reveal(to.line)
        show()
    }

    private fun show() {
        val from = anchor
        val range = from?.let { start ->
            val first = minOf(a = start, b = place)
            val last = maxOf(a = start, b = place)
            TerminalRange.of(from = first, to = last.moved(columns = 1), isBlock = isBlock)
        }
        pane.selecting.take(range)
        pane.mark()
    }

    private fun placeAfter(move: MarkMove): TerminalPlace {
        val screen = pane.view.screen
        val page = (screen.lines.size - 1).coerceAtLeast(1).toLong()
        return when (move) {
            MarkMove.Left -> place.moved(columns = -1)
            MarkMove.Right -> place.moved(columns = 1)
            MarkMove.Up -> place.moved(lines = -1)
            MarkMove.Down -> place.moved(lines = 1)
            MarkMove.PageUp -> place.moved(lines = -page)
            MarkMove.PageDown -> place.moved(lines = page)
            MarkMove.LineStart -> TerminalPlace(line = place.line, column = 0)
            MarkMove.LineEnd -> endOf(place.line)
            MarkMove.First -> TerminalPlace(line = screen.first, column = 0)
            MarkMove.Last -> endOf(session.read { terminal -> terminal.all() }.end.line)
            MarkMove.NextWord -> wordEdge(isBack = false)
            MarkMove.LastWord -> wordEdge(isBack = true)
        }.inside(screen)
    }

    private fun endOf(line: Long): TerminalPlace {
        val start = TerminalPlace(line = line, column = 0)
        val whole = TerminalRange.of(from = start, to = TerminalPlace(line = line, column = pane.view.screen.columns))
        val text = session.read { terminal -> terminal.text(whole) }
        return TerminalPlace(line = line, column = (text.length - 1).coerceAtLeast(0))
    }

    private fun wordEdge(isBack: Boolean): TerminalPlace = session.read { terminal ->
        val before = place.moved(columns = -1)
        val here = terminal.wordAt(place.takeIf { !isBack } ?: before)
        val edge = here?.run { start.takeIf { isBack } ?: end } ?: place.moved(columns = 1.takeIf { !isBack } ?: -1)
        val isGap = here == null || terminal.text(here).isBlank()
        val beside = edge.moved(columns = -1).takeIf { isBack } ?: edge
        val next = terminal.wordAt(beside)
        val isNextGap = next == null || terminal.text(next).isBlank()
        val isStep = isGap.takeIf { isBack } ?: isNextGap
        val other = next?.run { start.takeIf { isBack } ?: end }
        other.takeIf { isStep } ?: edge
    }

    private fun TerminalPlace.moved(lines: Long = 0, columns: Int = 0): TerminalPlace =
        TerminalPlace(line = line + lines, column = maxOf(a = 0, b = column + columns))

    private fun TerminalPlace.inside(screen: TerminalScreen): TerminalPlace = TerminalPlace(
        line = line.coerceIn(minimumValue = screen.first, maximumValue = screen.bottom + screen.lines.lastIndex),
        column = column.coerceIn(minimumValue = 0, maximumValue = maxOf(a = 0, b = screen.columns - 1)),
    )

    private companion object {
        val MARKS: Set<String> = setOf("v", " ")
        const val RECTANGLE: String = "r"
        const val COPY: String = "y"
        const val QUIT: String = "q"
    }
}
