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

import androidx.compose.ui.input.key.KeyEvent
import com.davils.kide.plugin.terminal.input.KeyReader
import com.davils.kide.plugin.terminal.input.KeyReading
import com.davils.kide.plugin.terminal.mode.KeyMode
import com.davils.kide.plugin.terminal.mode.ModeKey
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.input.InputWriter
import com.davils.kiro.platform.terminal.input.KeyKind
import com.davils.kiro.platform.terminal.input.KeyPress
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.platform.terminal.mode.TerminalModes
import com.davils.kiro.ui.terminal.input.TerminalGrid
import com.davils.kiro.ui.terminal.input.TerminalInput
import com.davils.kiro.ui.terminal.input.TerminalPointer

internal class PaneInput(private val pane: TerminalPane) : TerminalInput {
    private val session = pane.session
    private val reader: KeyReader = KeyReader(isMac = pane.options().isMac)
    private val hand: PaneHand = PaneHand(pane)

    override fun resize(grid: TerminalGrid) {
        val size = TerminalSize(
            columns = grid.columns.coerceIn(TerminalSize.MIN_COLUMNS..TerminalSize.MAX_COLUMNS),
            rows = grid.rows.coerceIn(1..TerminalSize.MAX_ROWS),
            cellWidth = grid.cellWidth.coerceIn(0..TerminalSize.MAX_CELL),
            cellHeight = grid.cellHeight.coerceIn(0..TerminalSize.MAX_CELL),
        )
        session.resize(size)
        pane.fitted()
    }

    override fun key(event: KeyEvent): Boolean {
        val modes = pane.modes
        val isOptionAlt = pane.options().isOptionAlt
        val mode = pane.mode
        if (mode != null) return steered(mode, reader.read(event = event, isOptionAlt = isOptionAlt, kittyFlags = 0))
        return when (val reading = reader.read(event, isOptionAlt, modes.keys.kittyFlags)) {
            KeyReading.Foreign -> false
            KeyReading.Waiting -> true
            is KeyReading.Press -> press(reading.press, modes)
            is KeyReading.Text -> written(reading.text)
        }
    }

    override fun text(text: String) {
        val mode = pane.mode
        mode?.take(ModeKey(key = null, sign = text)) ?: pane.write { _ -> text }
    }

    override fun point(pointer: TerminalPointer): Boolean = hand.point(pointer)

    override fun scroll(lines: Int, pointer: TerminalPointer) {
        hand.scroll(lines, pointer)
    }

    override fun scrollTo(top: Long) {
        pane.scrollTo(top)
    }

    override fun focus(isFocused: Boolean) {
        if (!isFocused) reader.forget()
        session.change { terminal -> terminal.focus(isFocused) }
    }

    private fun steered(mode: KeyMode, reading: KeyReading): Boolean {
        ModeKey.of(reading)?.let(mode::take)
        return reading != KeyReading.Foreign
    }

    private fun press(press: KeyPress, modes: TerminalModes): Boolean {
        val isAgain = press.key == TerminalKey.Enter && press.kind == KeyKind.Press
        if (isAgain && session.state.value.isOver) pane.wish(PaneWish.Restart)
        if (InputWriter(modes).key(press) == null) return press.kind == KeyKind.Release
        pane.write { target -> InputWriter(target.modes).key(press) }
        return true
    }

    private fun written(text: String): Boolean {
        pane.write { _ -> text }
        return true
    }
}
