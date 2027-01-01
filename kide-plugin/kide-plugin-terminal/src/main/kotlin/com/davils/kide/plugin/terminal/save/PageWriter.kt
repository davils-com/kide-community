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

package com.davils.kide.plugin.terminal.save

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.toArgb
import com.davils.kide.plugin.terminal.picture.PictureBook
import com.davils.kide.plugin.terminal.screen.ScreenMapper
import com.davils.kide.plugin.terminal.session.TerminalSession
import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.ui.terminal.screen.CellLook
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenRun

private const val RGB: Int = 0xFF_FFFF

private const val HEX: Int = 16

private const val DIGITS: Int = 6

internal object PageWriter {
    private val signs: Map<Char, String> = mapOf('&' to "&amp;", '<' to "&lt;", '>' to "&gt;", '"' to "&quot;")

    fun textOf(session: TerminalSession): String = session.read { terminal -> terminal.text(terminal.all()) }

    fun pageOf(session: TerminalSession): String {
        val colors = ScreenMapper.colorsOf(session.read { terminal -> terminal.frame() })
        val body = linesOf(session).joinToString(separator = "\n", transform = ::line)
        val style = "margin:0;padding:1em;background:${hex(colors.background)};color:${hex(colors.foreground)}"
        return """
            |<!DOCTYPE html>
            |<html>
            |<head><meta charset="utf-8"><title>Terminal</title></head>
            |<body style="$style"><pre style="font-family:monospace">
        """.trimMargin() + "$body</pre></body>\n</html>\n"
    }

    private fun linesOf(session: TerminalSession): List<ScreenLine> {
        val all = session.read(Terminal::all)
        val rows = session.read(Terminal::size).rows
        val last = all.end.line
        val lines = (all.start.line..last step rows.toLong()).flatMap { top ->
            val frame = session.read { terminal -> terminal.frame(top) }
            val screen = ScreenMapper.screenOf(
                frame = frame,
                colors = ScreenMapper.colorsOf(frame),
                book = PictureBook(),
            )
            screen.lines.drop((top - frame.top).toInt())
        }
        return lines.take((last - all.start.line + 1).toInt())
    }

    private fun line(line: ScreenLine): String {
        val builder = StringBuilder()
        var column = 0
        line.runs.forEach { run ->
            builder.append(" ".repeat((run.column - column).coerceAtLeast(0))).append(run(run))
            column = run.column + run.columns
        }
        return builder.toString().trimEnd()
    }

    private fun run(run: ScreenRun): String {
        val text = run.text.map { sign -> signs[sign] ?: sign.toString() }.joinToString(separator = "")
        val style = styleOf(run.look)
        return text.takeIf { style.isEmpty() } ?: "<span style=\"$style\">$text</span>"
    }

    private fun styleOf(look: CellLook): String {
        val lines = listOfNotNull(
            "underline".takeIf { look.underline != null },
            "line-through".takeIf { look.isStruck },
        )
        val parts = listOfNotNull(
            look.foreground.takeIf(Color::isSpecified)?.let { color -> "color:${hex(color)}" },
            look.background.takeIf(Color::isSpecified)?.let { color -> "background:${hex(color)}" },
            "font-weight:bold".takeIf { look.isBold },
            "font-style:italic".takeIf { look.isItalic },
            lines.takeIf { it.isNotEmpty() }?.joinToString(prefix = "text-decoration:", separator = " "),
        )
        return parts.joinToString(separator = ";")
    }

    private fun hex(color: Color): String {
        val value = color.toArgb() and RGB
        return "#" + value.toString(HEX).padStart(length = DIGITS, padChar = '0')
    }
}
