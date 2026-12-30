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

private const val DISC: Int = 1_100
private const val DISC_RADIUS: Float = 0.56f
private const val GAP: Float = 0.05f
private const val NIGHT_TONE: Float = 0.62f
private const val NIGHT_TINT: Float = 0.38f
private const val CRATER_TONE: Float = 0.6f

private val CRATERS: List<Crater> = listOf(
    Crater(x = 0.27f, y = -0.2f, radius = 0.1f),
    Crater(x = 0.19f, y = 0.24f, radius = 0.07f),
    Crater(x = 0.4f, y = 0.1f, radius = 0.05f),
)

internal fun eclipseFigure(): SwarmFigure {
    val day = sunPoints().filter { point -> point.x < -GAP }
    val night = seedsOf(count = DISC, radius = DISC_RADIUS).filter { point -> point.x > GAP && !isCrater(point) }
    val cooled = night.map { point -> point.copy(tone = NIGHT_TONE + point.tone * NIGHT_TINT) }
    val stars = starPoints().filter { star -> hypot(x = star.x, y = star.y) > CRATER_TONE }
    return SwarmFigure(points = (day + cooled + stars).mixed())
}

private fun isCrater(point: SwarmPoint): Boolean = CRATERS.any { crater ->
    hypot(x = point.x - crater.x, y = point.y - crater.y) < crater.radius
}
