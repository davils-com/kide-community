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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Duration.Companion.seconds

private const val DISC: Int = 620
private const val DISC_RADIUS: Float = 0.5f
private const val RAYS: Int = 12
private const val RAY_LENGTH: Int = 11
private const val RAY_WIDTH: Int = 3
private const val RAY_START: Float = 0.62f
private const val RAY_REACH: Float = 0.36f
private const val RAY_SPREAD: Float = 0.055f
private const val RAY_TONE: Float = 0.4f
private const val DISC_TONE: Float = 0.3f
private const val SECONDS_PER_TURN: Int = 80

internal fun sunFigure(): SwarmFigure = SwarmFigure(points = sunPoints().mixed(), roll = SECONDS_PER_TURN.seconds)

internal fun sunPoints(): List<SwarmPoint> {
    val disc = seedsOf(count = DISC, radius = DISC_RADIUS).map { point -> point.copy(tone = point.tone * DISC_TONE) }
    return disc + List(RAYS) { ray -> rayOf(ray) }.flatten()
}

private fun rayOf(ray: Int): List<SwarmPoint> = List(RAY_LENGTH * RAY_WIDTH) { index ->
    val along = index / RAY_WIDTH / (RAY_LENGTH - 1f)
    val across = (index % RAY_WIDTH - 1) * RAY_SPREAD * (1f - along)
    val angle = ray * TURN / RAYS
    val away = RAY_START + along * RAY_REACH
    SwarmPoint(
        x = cos(angle) * away - sin(angle) * across,
        y = sin(angle) * away + cos(angle) * across,
        tone = DISC_TONE + along * RAY_TONE,
    )
}
