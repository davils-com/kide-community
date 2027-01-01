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

import com.davils.kide.plugin.terminal.picture.PictureBook
import com.davils.kiro.platform.terminal.cursor.CursorShape
import com.davils.kiro.platform.terminal.cursor.TerminalCursor
import com.davils.kiro.platform.terminal.frame.TerminalCommand
import com.davils.kiro.platform.terminal.frame.TerminalFrame
import com.davils.kiro.ui.terminal.screen.ScreenBadge
import com.davils.kiro.ui.terminal.screen.ScreenBadgeKind
import com.davils.kiro.ui.terminal.screen.ScreenCursor
import com.davils.kiro.ui.terminal.screen.ScreenCursorShape
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.view.TerminalMarkColors

internal object ScreenMapper {
    private val shapes: Map<CursorShape, ScreenCursorShape> = mapOf(
        CursorShape.Block to ScreenCursorShape.Block,
        CursorShape.Underline to ScreenCursorShape.Underline,
        CursorShape.Bar to ScreenCursorShape.Bar,
    )

    fun colorsOf(frame: TerminalFrame): ScreenColors =
        ScreenColors(terminal = frame.colors, isReversed = frame.modes.isReversed)

    fun screenOf(
        frame: TerminalFrame,
        colors: ScreenColors,
        book: PictureBook,
        bookmarks: Set<Long> = emptySet(),
    ): TerminalScreen {
        val looks = CellLooks(colors)
        val mapper = LineMapper(looks)
        val layers = LayerMapper(colors, looks)
        val rows = frame.lines.indices.filter { row -> frame.top + row in bookmarks }
        val marked = rows.map { row -> ScreenBadge(row = row, kind = ScreenBadgeKind.Bookmark) }
        val extras = frame.extraCursors.cursors.mapNotNull { cursor ->
            val paint = layers.cursorColorsOf(frame = frame, line = cursor.line, column = cursor.column)
            cursorOf(frame = frame, cursor = cursor, colors = paint)
        }
        return TerminalScreen(
            columns = frame.size.columns,
            lines = frame.lines.map(mapper::map),
            cursors = listOfNotNull(cursorOf(frame = frame, cursor = frame.cursor)) + extras,
            badges = frame.commands.mapNotNull { command -> badgeOf(command, frame) } + marked,
            pictures = layers.picturesOf(frame, book),
            texts = frame.texts.map(layers::textOf),
            top = frame.top,
            first = frame.first,
            bottom = frame.bottom,
        )
    }

    private fun cursorOf(
        frame: TerminalFrame,
        cursor: TerminalCursor,
        colors: TerminalMarkColors? = null,
    ): ScreenCursor? {
        val line = frame.lineAt(cursor.line) ?: return null
        val column = cursor.column.coerceIn(minimumValue = 0, maximumValue = line.columns - 1)
        val shown = ScreenCursor(
            column = column,
            row = (cursor.line - frame.top).toInt(),
            shape = shapes.getValue(cursor.shape),
            columns = 2.takeIf { line.styleAt(column).isWide } ?: 1,
            isBlinking = cursor.isBlinking,
            colors = colors,
        )
        return shown.takeIf { cursor.isShown }
    }

    private fun badgeOf(command: TerminalCommand, frame: TerminalFrame): ScreenBadge? {
        if (command.startedAt == null) return null
        val isFine = command.exitCode == null || command.exitCode == 0
        val ended = ScreenBadgeKind.Success.takeIf { isFine } ?: ScreenBadgeKind.Failure
        val kind = ScreenBadgeKind.Open.takeIf { command.isRunning } ?: ended
        val line = command.input?.line ?: command.line
        return ScreenBadge(row = (line - frame.top).toInt(), kind = kind)
    }
}
