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

import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import com.davils.kiro.ui.terminal.screen.TerminalScreen

internal fun marksOf(range: TerminalRange?, kind: ScreenMarkKind, screen: TerminalScreen): List<ScreenMark> {
    val found = range ?: return emptyList()
    val first = maxOf(a = found.start.line, b = screen.top)
    val last = minOf(a = found.end.line, b = screen.top + screen.lines.size - 1)
    return (first..last).mapNotNull { line ->
        val cells = found.cellsOf(line, screen.columns)
        cells?.let { columns -> ScreenMark(row = (line - screen.top).toInt(), columns = columns, kind = kind) }
    }
}
