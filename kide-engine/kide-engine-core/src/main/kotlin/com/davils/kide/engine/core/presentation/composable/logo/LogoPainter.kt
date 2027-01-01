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

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toIntSize

private const val SMALLEST: Int = 16

internal class LogoPainter(private val image: ImageBitmap) : Painter() {
    private val steps: List<ImageBitmap> by lazy {
        val halves = generateSequence(image) { step -> step.takeIf(::isDivisible)?.let(::halfOf) }
        halves.toList().asReversed()
    }

    override val intrinsicSize: Size = Size(width = image.width.toFloat(), height = image.height.toFloat())

    override fun DrawScope.onDraw() {
        val space = size.toIntSize()
        val step = steps.find { step -> step.width >= space.width && step.height >= space.height } ?: image
        drawImage(image = step, dstSize = space)
    }
}

private fun isDivisible(image: ImageBitmap): Boolean = minOf(a = image.width, b = image.height) >= 2 * SMALLEST

private fun halfOf(image: ImageBitmap): ImageBitmap {
    val half = ImageBitmap(width = image.width / 2, height = image.height / 2)
    Canvas(half).drawImageRect(
        image = image,
        dstSize = IntSize(width = half.width, height = half.height),
        paint = Paint(),
    )
    return half
}
