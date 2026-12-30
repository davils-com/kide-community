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
import androidx.compose.ui.util.lerp
import com.davils.kiro.ui.motion.noise.rangeOf
import com.davils.kiro.ui.motion.noise.unitOf
import kotlin.math.PI
import kotlin.math.sin

private const val SALT_DELAY: Int = 1
private const val SALT_START_X: Int = 2
private const val SALT_START_Y: Int = 3
private const val SALT_SWIRL: Int = 4
private const val RISE: Float = 0.5f
private const val SCATTER: Float = 0.14f
private const val SHARE: Float = 0.36f
private const val START_LEFT: Float = -0.1f
private const val START_RIGHT: Float = 1.1f
private const val START_TOP: Float = 1.12f
private const val START_BOTTOM: Float = 1.5f
private const val SWIRL: Float = 0.16f
private const val TAU: Float = (PI * 2).toFloat()

internal fun arrivalOf(target: Offset, index: Int, progress: Float, seed: Int): Float {
    val scatter = unitOf(x = index, y = SALT_DELAY, seed = seed) * SCATTER
    val delay = (1f - target.y) * RISE + scatter
    val local = ((progress - delay) / SHARE).coerceIn(minimumValue = 0f, maximumValue = 1f)
    val left = 1f - local
    return 1f - left * left * left
}

internal fun flightOf(target: Offset, index: Int, arrival: Float, seed: Int): Offset {
    val startX = rangeOf(from = START_LEFT, to = START_RIGHT, x = index, y = SALT_START_X, seed = seed)
    val startY = rangeOf(from = START_TOP, to = START_BOTTOM, x = index, y = SALT_START_Y, seed = seed)
    val turn = unitOf(x = index, y = SALT_SWIRL, seed = seed) + arrival
    val swirl = sin(turn * TAU) * SWIRL * (1f - arrival)
    return Offset(
        x = lerp(start = startX, stop = target.x, fraction = arrival) + swirl,
        y = lerp(start = startY, stop = target.y, fraction = arrival),
    )
}
