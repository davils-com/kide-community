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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.davils.kide.engine.core.presentation.composable.phoenix.EMBER
import com.davils.kide.engine.core.presentation.composable.phoenix.FLAME
import com.davils.kide.engine.core.presentation.composable.phoenix.LIGHT
import com.davils.kide.engine.core.presentation.composable.phoenix.ORCHID
import com.davils.kide.engine.core.presentation.composable.phoenix.Silhouette
import com.davils.kide.engine.core.presentation.composable.phoenix.VIOLET
import com.davils.kiro.ui.motion.art.ArtFrame
import com.davils.kiro.ui.motion.art.ArtRenderer
import com.davils.kiro.ui.motion.noise.pickOf
import com.davils.kiro.ui.motion.noise.unitOf
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val TAU: Float = (PI * 2).toFloat()
private const val HALF: Float = 0.5f
private const val SPAN: Float = 0.84f
private const val CENTER_Y: Float = 0.54f
private const val SWAY: Float = 0.26f
private const val FOLD: Float = 0.45f
private const val DEPTH: Float = 0.5f
private const val SALT_CHANGE: Int = 11
private const val SALT_SPARK_X: Int = 12
private const val SALT_SPARK_PACE: Int = 13
private const val SALT_SPARK_START: Int = 14
private const val SALT_TINT: Int = 15
private const val FLIGHT_CHANGES: Float = 14f
private const val REST_CHANGES: Float = 0.7f
private const val WAVE_REACH: Float = 0.2f
private const val TINT_HEIGHT: Float = 0.75f
private const val TINT_SCATTER: Float = 0.35f
private const val REST_ALPHA: Float = 0.9f
private const val GLOW_ALPHA: Float = 0.34f
private const val GLOW_REACH: Float = 0.62f
private const val SPARKS: Int = 46
private const val SPARK_DRIFT: Float = 0.05f
private const val SPARK_RADIUS: Float = 1.3f
private const val SPARK_RISE: Float = 1.1f

private val SWAY_PERIOD: Duration = 7.seconds
private val WAVE_PERIOD: Duration = 2.6.seconds
private val SPARK_PERIOD: Duration = 6.seconds

internal class PhoenixRenderer(private val silhouette: Silhouette, private val glyphs: Glyphs) : ArtRenderer {
    override fun DrawScope.drawFrame(frame: ArtFrame) {
        val progress = frame.inputs.progress ?: 1f
        glow(progress)
        sparks(frame)
        if (glyphs.size == 0) return
        val sway = sin(frame.time.phase(SWAY_PERIOD).toFloat() * TAU) * SWAY
        silhouette.cells.forEachIndexed { index, target ->
            val arrival = arrivalOf(target = target, index = index, progress = progress, seed = frame.seed.value)
            if (arrival > 0f) symbol(frame = frame, index = index, arrival = arrival, sway = sway)
        }
    }

    private fun DrawScope.symbol(frame: ArtFrame, index: Int, arrival: Float, sway: Float) {
        val seed = frame.seed.value
        val target = silhouette.cells[index]
        val place = flightOf(target = target, index = index, arrival = arrival, seed = seed)
        val side = place.x - HALF
        val depth = (abs(side) * FOLD * cos(sway) + side * sin(sway)) * arrival
        val turned = side * cos(sway) + abs(side) * FOLD * sin(sway) * arrival
        val span = size.minDimension * SPAN
        val center = Offset(
            x = size.width * HALF + turned * span,
            y = size.height * CENTER_Y + (place.y - HALF) * span,
        )
        val shine = shineOf(target = target, phase = frame.time.phase(WAVE_PERIOD).toFloat()) * arrival
        val scatter = unitOf(x = index, y = SALT_TINT, seed = seed) * TINT_SCATTER
        val tint = (1f - target.y) * TINT_HEIGHT + scatter
        val rest = lerp(start = VIOLET, stop = ORCHID, fraction = tint.coerceAtMost(maximumValue = 1f))
        val color = colorOf(arrival = arrival, rest = rest, shine = shine)
        val alpha = REST_ALPHA + (1f - REST_ALPHA) * shine
        val changes = changesOf(frame = frame, index = index, arrival = arrival)
        val sign = pickOf(size = glyphs.size, x = index, y = changes, z = SALT_CHANGE, seed = seed)
        with(glyphs) {
            glyph(
                index = sign,
                center = center,
                magnification = 1f + depth * DEPTH + (1f - arrival),
                color = color.copy(alpha = alpha),
            )
        }
    }

    private fun changesOf(frame: ArtFrame, index: Int, arrival: Float): Int {
        val offset = unitOf(x = index, y = SALT_CHANGE, seed = frame.seed.value)
        return (frame.time.seconds * changeRateOf(arrival) + offset).toInt()
    }

    private fun DrawScope.glow(progress: Float) {
        val center = Offset(x = size.width * HALF, y = size.height * CENTER_Y)
        val colors = listOf(VIOLET.copy(alpha = GLOW_ALPHA * progress), Color.Transparent)
        drawRect(Brush.radialGradient(colors = colors, center = center, radius = size.maxDimension * GLOW_REACH))
    }

    private fun DrawScope.sparks(frame: ArtFrame) {
        val seed = frame.seed.value
        val phase = frame.time.phase(SPARK_PERIOD).toFloat()
        repeat(SPARKS) { index ->
            val pace = 1f + pickOf(size = 2, x = index, y = SALT_SPARK_PACE, seed = seed)
            val risen = (phase * pace + unitOf(x = index, y = SALT_SPARK_START, seed = seed)).mod(1f)
            val drift = sin((risen + index) * TAU) * SPARK_DRIFT
            val x = unitOf(x = index, y = SALT_SPARK_X, seed = seed) + drift
            drawCircle(
                color = lerp(start = EMBER, stop = FLAME, fraction = risen),
                radius = SPARK_RADIUS * density * (1f - risen * HALF),
                center = Offset(x = x * size.width, y = (1f - risen * SPARK_RISE) * size.height),
                alpha = (1f - risen) * HALF,
            )
        }
    }
}

private fun changeRateOf(arrival: Float): Float {
    if (arrival < 1f) return FLIGHT_CHANGES
    return REST_CHANGES
}

private fun colorOf(arrival: Float, rest: Color, shine: Float): Color {
    val heat = (arrival / HALF).coerceAtMost(maximumValue = 1f)
    val calm = ((arrival - HALF) / HALF).coerceAtLeast(minimumValue = 0f)
    val burning = lerp(start = EMBER, stop = FLAME, fraction = heat)
    val cooled = lerp(start = burning, stop = rest, fraction = calm)
    return lerp(start = cooled, stop = LIGHT, fraction = shine)
}

private fun shineOf(target: Offset, phase: Float): Float {
    val front = 1f + WAVE_REACH - phase * (1f + WAVE_REACH * 2)
    val distance = abs(target.y + abs(target.x - HALF) * FOLD - front)
    return (1f - distance / WAVE_REACH).coerceAtLeast(minimumValue = 0f)
}
