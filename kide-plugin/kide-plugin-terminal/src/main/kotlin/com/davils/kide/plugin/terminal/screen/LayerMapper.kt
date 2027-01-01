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
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.davils.kide.plugin.terminal.picture.PictureBook
import com.davils.kiro.platform.terminal.cursor.CursorPaint
import com.davils.kiro.platform.terminal.frame.CellArea
import com.davils.kiro.platform.terminal.frame.ShownPicture
import com.davils.kiro.platform.terminal.frame.ShownText
import com.davils.kiro.platform.terminal.frame.TerminalFrame
import com.davils.kiro.platform.terminal.frame.TextSide
import com.davils.kiro.platform.terminal.picture.PictureLayer
import com.davils.kiro.ui.terminal.screen.ScreenArea
import com.davils.kiro.ui.terminal.screen.ScreenPicture
import com.davils.kiro.ui.terminal.screen.ScreenPictureLayer
import com.davils.kiro.ui.terminal.screen.ScreenText
import com.davils.kiro.ui.terminal.view.TerminalMarkColors

internal class LayerMapper(private val colors: ScreenColors, private val looks: CellLooks) {
    fun picturesOf(frame: TerminalFrame, book: PictureBook): List<ScreenPicture> {
        book.show(frame.pictures.map { shown -> shown.picture })
        return frame.pictures.mapNotNull { shown -> pictureOf(shown, book) }
    }

    fun textOf(shown: ShownText): ScreenText = ScreenText(
        text = shown.text,
        scale = shown.scale,
        area = areaOf(shown.area),
        rows = shown.rows,
        columns = shown.columns,
        look = looks.of(shown),
        across = SIDES.getValue(shown.across),
        down = SIDES.getValue(shown.down),
    )

    fun cursorColorsOf(frame: TerminalFrame, line: Long, column: Int): TerminalMarkColors? {
        val cursors = frame.extraCursors
        val isUsual = cursors.paint == CursorPaint.Usual && cursors.textPaint == CursorPaint.Usual
        val cells = frame.lineAt(line).takeIf { !isUsual } ?: return null
        val look = looks.at(cells, column)
        val front = look.foreground.takeOrElse { colors.foreground }
        val back = look.background.takeOrElse { colors.background }
        val isSwapped = cursors.paint.isSwapped
        return TerminalMarkColors(
            background = colorOf(paint = cursors.paint, swapped = front, usual = colors.cursor),
            foreground = back.takeIf { isSwapped }
                ?: colorOf(paint = cursors.textPaint, swapped = back, usual = colors.background),
        )
    }

    private fun colorOf(paint: CursorPaint, swapped: Color, usual: Color): Color {
        val chosen = paint.color?.let(colors.terminal::rgbOf)?.let(::colorOf)
        return swapped.takeIf { paint.isSwapped } ?: chosen ?: usual
    }

    private fun pictureOf(shown: ShownPicture, book: PictureBook): ScreenPicture? {
        val image = book.imageOf(shown.picture) ?: return null
        val cut = shown.cut
        val size = IntSize(width = cut.width, height = cut.height)
        return ScreenPicture(
            image = image,
            cut = IntRect(offset = IntOffset(x = cut.x, y = cut.y), size = size),
            area = areaOf(shown.area),
            rows = shown.rows,
            columns = shown.columns,
            layer = LAYERS.getValue(shown.layer),
        )
    }

    private fun areaOf(area: CellArea): ScreenArea =
        ScreenArea(left = area.left, top = area.top, width = area.width, height = area.height)

    private companion object {
        val SIDES: Map<TextSide, Float> = mapOf(TextSide.Start to 0f, TextSide.End to 1f, TextSide.Center to 0.5f)

        val LAYERS: Map<PictureLayer, ScreenPictureLayer> = mapOf(
            PictureLayer.BelowBackground to ScreenPictureLayer.BelowBackground,
            PictureLayer.BelowText to ScreenPictureLayer.BelowText,
            PictureLayer.AboveText to ScreenPictureLayer.AboveText,
        )
    }
}
