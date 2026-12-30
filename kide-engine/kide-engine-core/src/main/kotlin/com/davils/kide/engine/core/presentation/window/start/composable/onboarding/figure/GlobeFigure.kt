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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding.figure

import com.davils.kiro.ui.motion.art.swarm.SwarmFigure
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val CANDIDATES: Int = 8_400
private const val RADIUS: Float = 0.86f
private const val OCEAN: Int = 520
private const val SCALE: Float = 0.68f
private const val LAND_TONE: Float = 0.25f
private const val LAND_TINT: Float = 0.2f
private const val OCEAN_TONE: Float = 0.82f
private const val TILT: Float = 0.6f
private const val REST_TILT: Float = 14f
private const val SECONDS_PER_TURN: Int = 36

internal fun globeFigure(): SwarmFigure {
    val land = sphereOf(count = CANDIDATES, radius = RADIUS).filter { point -> isLand(point = point, radius = RADIUS) }
    val ocean = sphereOf(count = OCEAN, radius = RADIUS).filterNot { point -> isLand(point = point, radius = RADIUS) }
    val lit = land.map { point -> point.copy(tone = LAND_TONE + point.y * LAND_TINT) }
    val points = lit + ocean.map { point -> point.copy(tone = OCEAN_TONE) }
    return SwarmFigure(points = points.mixed(), scale = SCALE)
}

internal fun SwarmFigure.turnedTo(tag: String?): SwarmFigure {
    val region = regionOf(tag) ?: return copy(pitch = REST_TILT, spin = SECONDS_PER_TURN.seconds)
    return copy(
        symbols = region.symbols,
        yaw = -region.longitude,
        pitch = region.latitude * TILT,
        spin = Duration.INFINITE,
    )
}
