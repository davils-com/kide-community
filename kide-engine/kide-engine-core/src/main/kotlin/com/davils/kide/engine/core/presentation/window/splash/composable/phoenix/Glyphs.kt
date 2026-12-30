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

package com.davils.kide.engine.core.presentation.window.splash.composable.phoenix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.davils.kiro.ui.motion.art.ArtContext

private const val SYMBOLS: String = "{}()<>[];=+*/&|!?#@01"
private const val HALF: Float = 0.5f

private val FONT_SIZE = 6.sp

internal class Glyphs(context: ArtContext) {
    private val layouts: List<TextLayoutResult> = layoutsOf(context)

    val size: Int get() = layouts.size

    fun DrawScope.glyph(index: Int, center: Offset, magnification: Float, color: Color) {
        val layout = layouts[index]
        val corner = Offset(
            x = center.x - layout.size.width * HALF,
            y = center.y - layout.size.height * HALF,
        )
        scale(scale = magnification, pivot = center) {
            drawText(textLayoutResult = layout, color = color, topLeft = corner)
        }
    }
}

private fun layoutsOf(context: ArtContext): List<TextLayoutResult> {
    val measurer = context.textMeasurer ?: return emptyList()
    val family = context.theme.typography.families.mono
    val style = TextStyle(fontFamily = family, fontSize = FONT_SIZE, fontWeight = FontWeight.Bold)
    return SYMBOLS.map { symbol -> measurer.measure(text = "$symbol", style = style) }
}
