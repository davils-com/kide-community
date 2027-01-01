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

package com.davils.kide.plugin.terminal.screen

import com.davils.kiro.platform.terminal.cell.LineSize
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.ui.terminal.screen.CellLook
import com.davils.kiro.ui.terminal.screen.LineScale
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenRun

internal class LineMapper(private val looks: CellLooks) {
    private val text = StringBuilder()
    private val runs: MutableList<ScreenRun> = mutableListOf()
    private var start: Int = 0
    private var look: CellLook = CellLook.Default

    fun map(line: TerminalLine): ScreenLine {
        runs.clear()
        for (column in 0 until line.columns) cell(line, column)
        finish()
        return ScreenLine(runs = runs.toList(), scale = SCALES.getValue(line.size))
    }

    private fun cell(line: TerminalLine, column: Int) {
        val style = line.styleAt(column)
        if (style.isScaled) return single(column = column, sign = " ", found = looks.behind(line, column))
        if (style.isSecondHalf) return
        val written = line.textAt(column).takeUnless { text -> style.isHidden || text.isEmpty() }
        val sign = written ?: " "
        val found = looks.at(line, column)
        val isCluster = style.isWide || sign.length > 1
        if (isCluster) cluster(column = column, columns = 2.takeIf { style.isWide } ?: 1, sign = sign, found = found)
        if (!isCluster) single(column = column, sign = sign, found = found)
    }

    private fun cluster(column: Int, columns: Int, sign: String, found: CellLook) {
        finish()
        runs += ScreenRun(column = column, columns = columns, text = sign, look = found, isCluster = true)
    }

    private fun single(column: Int, sign: String, found: CellLook) {
        val isNext = text.isNotEmpty() && start + text.length == column && found == look
        if (!isNext) {
            finish()
            start = column
            look = found
        }
        text.append(sign)
    }

    private fun finish() {
        val isShown = text.isNotBlank() || look != CellLook.Default
        if (text.isNotEmpty() && isShown) {
            runs += ScreenRun(column = start, columns = text.length, text = "$text", look = look)
        }
        text.clear()
    }

    private companion object {
        val SCALES: Map<LineSize, LineScale> = mapOf(
            LineSize.Normal to LineScale.Single,
            LineSize.DoubleWidth to LineScale.Wide,
            LineSize.DoubleTop to LineScale.UpperHalf,
            LineSize.DoubleBottom to LineScale.LowerHalf,
        )
    }
}
