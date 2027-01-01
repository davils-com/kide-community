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

package com.davils.kide.engine.core.presentation.composable.logo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeBetween
import io.kotest.matchers.shouldBe

private const val SIDE: Int = 256
private const val HALF: Float = 0.5f
private const val TOLERANCE: Float = 0.02f
private val SMALL: List<Int> = listOf(16, 24, 48, 100)

private fun striped(): ImageBitmap {
    val image = ImageBitmap(width = SIDE, height = SIDE)
    val canvas = Canvas(image)
    val paint = Paint().apply { color = Color.Black }
    for (column in 0 until SIDE step 2) {
        val start = Offset(x = column.toFloat(), y = 0f)
        val stripe = Size(width = 1f, height = SIDE.toFloat())
        canvas.drawRect(rect = Rect(offset = start, size = stripe), paint = paint)
    }
    return image
}

private fun drawn(painter: Painter, side: Int): PixelMap {
    val image = ImageBitmap(width = side, height = side)
    val size = Size(width = side.toFloat(), height = side.toFloat())
    CanvasDrawScope().draw(
        density = Density(density = 1f),
        layoutDirection = LayoutDirection.Ltr,
        canvas = Canvas(image),
        size = size,
    ) {
        with(painter) { draw(size) }
    }
    return image.toPixelMap()
}

class LogoPainterTest : FunSpec({
    context("a logo") {
        test("mixes what a small size has no room for instead of leaving it out") {
            val painter = LogoPainter(striped())
            painter.intrinsicSize shouldBe Size(width = SIDE.toFloat(), height = SIDE.toFloat())
            SMALL.forEach { side ->
                val pixels = drawn(painter = painter, side = side)
                val alphas = (0 until side).map { column -> pixels[column, side / 2].alpha }
                alphas.forEach { alpha -> alpha.shouldBeBetween(a = HALF, b = HALF, tolerance = TOLERANCE) }
            }
        }

        test("is the picture itself in its own size and above") {
            val painter = LogoPainter(striped())
            val pixels = drawn(painter = painter, side = SIDE)
            pixels[0, 0].alpha shouldBe 1f
            pixels[1, 0].alpha shouldBe 0f
            drawn(painter = painter, side = 2 * SIDE)[0, 0].alpha shouldBe 1f
        }
    }
})
