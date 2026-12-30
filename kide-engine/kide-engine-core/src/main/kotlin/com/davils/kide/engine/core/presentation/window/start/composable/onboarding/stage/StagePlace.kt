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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding.stage

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.SPLASH_WINDOW_SIZE
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW_SIZE
import com.davils.kiro.ui.motion.art.swarm.SwarmFigure

internal val WIDE: Dp = 900.dp

private const val SPLASH_SHARE: Float = 0.84f
private const val SPLASH_SCALE: Float = 0.55f
private const val CENTER: Float = 0.5f
private const val ASIDE: Float = 0.71f
private const val PLAY_Y: Float = 0.48f
private const val PLAY_SIZE: Float = 0.88f
private const val ABOVE: Float = -0.7f

internal val STAGE: DpSize = START_WINDOW_SIZE

private val SPLASH_PANEL: Dp = SPLASH_WINDOW_SIZE.width / 2
private val SPLASH_DROP: Dp = (-4).dp

internal class StagePlace(val center: Offset, val size: Float, val scale: Float = 1f)

internal fun SwarmFigure.at(place: StagePlace): SwarmFigure =
    copy(center = place.center, size = place.size, scale = place.scale)

internal fun placeOf(act: StageAct, stage: DpSize, direction: LayoutDirection): StagePlace {
    val side = sideOf(width = stage.width, direction = direction)
    val size = PLAY_SIZE * shareOf(kept = STAGE.height, whole = minOf(a = stage.width, b = stage.height))
    return when (act) {
        StageAct.Arrival -> arrivalOn(stage = stage, direction = direction)
        StageAct.Play -> StagePlace(center = Offset(x = side, y = PLAY_Y), size = size)
        StageAct.Departure -> StagePlace(center = Offset(x = side, y = ABOVE), size = size)
    }
}

private fun arrivalOn(stage: DpSize, direction: LayoutDirection): StagePlace {
    val width = stage.width.coerceAtLeast(minimumValue = 1.dp)
    val height = stage.height.coerceAtLeast(minimumValue = 1.dp)
    val aside = when (direction) {
        LayoutDirection.Ltr -> SPLASH_PANEL / 2
        LayoutDirection.Rtl -> -SPLASH_PANEL / 2
    }
    return StagePlace(
        center = Offset(x = CENTER + aside / width, y = CENTER + SPLASH_DROP / height),
        size = SPLASH_PANEL * SPLASH_SHARE / minOf(a = width, b = height),
        scale = SPLASH_SCALE,
    )
}

private fun sideOf(width: Dp, direction: LayoutDirection): Float {
    if (width < WIDE) return CENTER
    val aside = (ASIDE - CENTER) * shareOf(kept = STAGE.width, whole = width)
    return when (direction) {
        LayoutDirection.Ltr -> CENTER + aside
        LayoutDirection.Rtl -> CENTER - aside
    }
}

private fun shareOf(kept: Dp, whole: Dp): Float = (kept / whole.coerceAtLeast(minimumValue = 1.dp)).coerceAtMost(1f)
