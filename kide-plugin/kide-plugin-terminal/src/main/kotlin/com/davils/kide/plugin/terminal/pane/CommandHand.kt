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

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.frame.TerminalCommand
import com.davils.kiro.platform.terminal.frame.TerminalFrame
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.input.InputWriter
import com.davils.kiro.platform.terminal.input.KeyPress
import com.davils.kiro.platform.terminal.input.TerminalKey

internal class CommandHand(private val pane: TerminalPane) {
    private val session = pane.session

    fun turn(isBack: Boolean) {
        val screen = pane.view.screen
        val end = screen.top + screen.lines.size
        val usual = screen.top.takeIf { screen.top < screen.bottom } ?: end
        val from = pane.told?.line ?: usual
        val found = session.read { terminal ->
            when (isBack) {
                true -> startedFrom(from, terminal::commandBefore)
                false -> startedFrom(from, terminal::commandAfter)
            }
        }
        if (found != null) pane.show(found)
        if (found == null && !isBack) pane.scrollTo(screen.bottom)
    }

    fun selectOutput() {
        val screen = pane.view.screen
        val end = screen.top + screen.lines.size
        val line = pane.told?.run { line + 1 } ?: end
        val range = session.read { terminal -> outputAbove(terminal, line) } ?: return
        pane.selecting.take(range)
        pane.mark()
    }

    fun moveTo(place: TerminalPlace) {
        val steps = session.read { terminal -> stepsTo(terminal, place) }
        if (steps == 0) return
        val key = TerminalKey.Left.takeIf { steps < 0 } ?: TerminalKey.Right
        val step = InputWriter(pane.modes).key(KeyPress(key)) ?: return
        val count = steps.coerceAtLeast(-steps)
        pane.send(step.repeat(count))
    }

    private fun startedFrom(line: Long, step: (Long) -> TerminalCommand?): TerminalCommand? {
        val commands = generateSequence(step(line)) { command -> step(command.line) }
        return commands.firstOrNull { command -> command.startedAt != null }
    }

    private fun outputAbove(terminal: Terminal, line: Long): TerminalRange? {
        val last = terminal.commandBefore(line)
        val commands = generateSequence(last) { command -> terminal.commandBefore(command.line) }
        return commands.firstNotNullOfOrNull(terminal::outputOf)
    }

    private fun stepsTo(terminal: Terminal, place: TerminalPlace): Int {
        val frame = terminal.frame()
        val cursor = TerminalPlace(line = frame.cursor.line, column = frame.cursor.column)
        val command = terminal.commandBefore(cursor.line + 1)?.takeIf { found -> isAtPrompt(found, frame) }
        val begin = command?.run { input ?: place }
        val start = begin?.takeIf { found -> isOneLine(terminal, found, place, cursor) } ?: return 0
        val wanted = maxOf(a = place, b = start)
        val count = signsIn(frame = frame, range = TerminalRange.of(from = wanted, to = cursor))
        return count.takeIf { wanted > cursor } ?: -count
    }

    private fun isOneLine(terminal: Terminal, vararg places: TerminalPlace): Boolean {
        val lines = places.map(terminal::lineOf)
        return lines.distinct().size == 1
    }

    private fun isAtPrompt(command: TerminalCommand, frame: TerminalFrame): Boolean =
        command.startedAt == null && !frame.isAlternate

    private fun signsIn(frame: TerminalFrame, range: TerminalRange): Int {
        val lines = range.start.line..range.end.line
        return lines.sumOf { number ->
            val line = frame.lines.getOrNull((number - frame.top).toInt())
            val cells = range.cellsOf(line = number, columns = frame.size.columns)
            signsIn(line, cells)
        }
    }

    private fun signsIn(line: TerminalLine?, cells: IntRange?): Int {
        if (line == null || cells == null) return 0
        return cells.count { column -> column < line.length && !line.styleAt(column).isSecondHalf }
    }
}
