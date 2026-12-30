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

import com.davils.kiro.ui.motion.art.swarm.SwarmPoint
import com.davils.kiro.ui.motion.noise.unitOf
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal const val TURN: Float = (PI * 2).toFloat()

private const val GOLDEN_ANGLE: Float = 2.399_963_2f
private const val ORDER: Int = 7

internal fun List<SwarmPoint>.mixed(): List<SwarmPoint> {
    val order = indices.sortedBy { index -> unitOf(x = index, y = 0, seed = ORDER) }
    return order.map { index -> this[index] }
}

internal fun seedsOf(count: Int, radius: Float): List<SwarmPoint> = List(count) { index ->
    val away = sqrt((index + 1f) / count)
    val angle = index * GOLDEN_ANGLE
    SwarmPoint(
        x = cos(angle) * away * radius,
        y = sin(angle) * away * radius,
        z = sqrt(1f - away * away) * radius,
        tone = away,
    )
}

internal fun sphereOf(count: Int, radius: Float): List<SwarmPoint> = List(count) { index ->
    val height = 1f - (index * 2f + 1f) / count
    val around = sqrt(1f - height * height)
    val angle = index * GOLDEN_ANGLE
    SwarmPoint(
        x = cos(angle) * around * radius,
        y = height * radius,
        z = sin(angle) * around * radius,
        tone = 1f,
    )
}
