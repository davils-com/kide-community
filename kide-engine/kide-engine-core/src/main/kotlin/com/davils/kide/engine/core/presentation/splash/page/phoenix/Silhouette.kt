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

package com.davils.kide.engine.core.presentation.splash.page.phoenix

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

internal const val SILHOUETTE_CELLS: Int = 64

private const val SAMPLES: Int = 6
private const val HALF: Float = 0.5f
private const val COVERAGE: Float = 0.5f

internal class Silhouette(val cells: List<Offset>)

internal fun silhouetteOf(painter: Painter): Silhouette {
    val pixels = pixelsOf(painter)
    val filled = (0 until SILHOUETTE_CELLS * SILHOUETTE_CELLS).filter { index ->
        coverageOf(pixels = pixels, column = index % SILHOUETTE_CELLS, row = index / SILHOUETTE_CELLS) >= COVERAGE
    }
    return Silhouette(cells = filled.map(::centerOf))
}

private fun pixelsOf(painter: Painter): PixelMap {
    val side = SILHOUETTE_CELLS * SAMPLES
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

private fun coverageOf(pixels: PixelMap, column: Int, row: Int): Float {
    val alphas = (0 until SAMPLES * SAMPLES).map { sample ->
        pixels[column * SAMPLES + sample % SAMPLES, row * SAMPLES + sample / SAMPLES].alpha
    }
    return alphas.sum() / alphas.size
}

private fun centerOf(index: Int): Offset = Offset(
    x = (index % SILHOUETTE_CELLS + HALF) / SILHOUETTE_CELLS,
    y = (index / SILHOUETTE_CELLS + HALF) / SILHOUETTE_CELLS,
)
