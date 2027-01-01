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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.davils.kiro.platform.terminal.cell.CellColor
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.cell.UnderlineKind
import com.davils.kiro.platform.terminal.frame.ShownText
import com.davils.kiro.ui.terminal.screen.CellLook
import com.davils.kiro.ui.terminal.screen.UnderlineLook

private const val FAINT: Float = 0.45f

private const val OPAQUE: Int = 0xFF shl 24

internal fun colorOf(rgb: Int): Color = Color(rgb or OPAQUE)

internal class CellLooks(private val colors: ScreenColors) {
    private val known: MutableMap<CellCoat, CellLook> = mutableMapOf()

    fun at(line: TerminalLine, column: Int): CellLook {
        val coat = CellCoat.of(line, column)
        return known.getOrPut(coat) { look(coat) }
    }

    fun of(text: ShownText): CellLook {
        val coat = CellCoat(
            front = text.front,
            back = text.back,
            underline = CellColor.Default,
            style = text.style,
        )
        return known.getOrPut(coat) { look(coat) }
    }

    fun behind(line: TerminalLine, column: Int): CellLook = CellLook(background = at(line, column).background)

    private fun look(coat: CellCoat): CellLook {
        val style = coat.style
        val front = shown(coat.front)
        val back = shown(coat.back)
        val first = (back ?: colors.background).takeIf { style.isInverse } ?: front
        val second = (front ?: colors.foreground).takeIf { style.isInverse } ?: back
        return CellLook(
            foreground = faded(color = first, behind = second, isFaint = style.isFaint) ?: Color.Unspecified,
            background = second ?: Color.Unspecified,
            isBold = style.isBold,
            isItalic = style.isItalic,
            isBlinking = style.isBlinking,
            isStruck = style.isStruck,
            isOverlined = style.isOverlined,
            underline = UNDERLINES[style.underline],
            underlineColor = shown(coat.underline) ?: Color.Unspecified,
        )
    }

    private fun shown(color: CellColor): Color? = colors.terminal.rgbOf(color)?.let(::colorOf)

    private fun faded(color: Color?, behind: Color?, isFaint: Boolean): Color? {
        if (!isFaint) return color
        return lerp(start = color ?: colors.foreground, stop = behind ?: colors.background, fraction = FAINT)
    }

    private companion object {
        val UNDERLINES: Map<UnderlineKind, UnderlineLook> = mapOf(
            UnderlineKind.Single to UnderlineLook.Straight,
            UnderlineKind.Double to UnderlineLook.Double,
            UnderlineKind.Curly to UnderlineLook.Curly,
            UnderlineKind.Dotted to UnderlineLook.Dotted,
            UnderlineKind.Dashed to UnderlineLook.Dashed,
        )
    }
}
