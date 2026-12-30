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
import com.davils.kiro.ui.motion.art.swarm.SwarmPoint
import kotlin.math.hypot

private const val DISC: Int = 1_500
private const val DISC_RADIUS: Float = 0.8f
private const val SHADOW_X: Float = 0.34f
private const val SHADOW_Y: Float = -0.16f
private const val SHADOW_RADIUS: Float = 0.68f
private const val MOON_TONE: Float = 0.6f
private const val MOON_TINT: Float = 0.4f
private const val STARS: Int = 5
private const val STAR_POINTS: Int = 9
private const val STAR_REACH: Float = 0.055f

private val STAR_PLACES: List<SwarmPoint> = listOf(
    SwarmPoint(x = 0.28f, y = -0.3f),
    SwarmPoint(x = 0.62f, y = -0.62f),
    SwarmPoint(x = 0.7f, y = -0.08f),
    SwarmPoint(x = 0.36f, y = 0.2f),
    SwarmPoint(x = 0.86f, y = -0.36f),
)

internal fun moonFigure(): SwarmFigure = SwarmFigure(points = (moonPoints() + starPoints()).mixed())

private fun moonPoints(): List<SwarmPoint> {
    val disc = seedsOf(count = DISC, radius = DISC_RADIUS)
    val lit = disc.filter { point -> hypot(x = point.x - SHADOW_X, y = point.y - SHADOW_Y) > SHADOW_RADIUS }
    return lit.map { point -> point.copy(tone = MOON_TONE + (point.y + 1f) / 2f * MOON_TINT) }
}

internal fun starPoints(): List<SwarmPoint> = STAR_PLACES.take(STARS).flatMap { star -> crossAt(star) }

private fun crossAt(star: SwarmPoint): List<SwarmPoint> = List(STAR_POINTS) { index ->
    val away = (index + 1) / 2 * STAR_REACH / 2f * (index % 2 * 2 - 1)
    val isUpright = index % (2 * 2) < 2
    SwarmPoint(
        x = star.x + away.takeIf { isUpright }.orZero(),
        y = star.y + away.takeUnless { isUpright }.orZero(),
        tone = 1f,
    )
}

private fun Float?.orZero(): Float = this ?: 0f
