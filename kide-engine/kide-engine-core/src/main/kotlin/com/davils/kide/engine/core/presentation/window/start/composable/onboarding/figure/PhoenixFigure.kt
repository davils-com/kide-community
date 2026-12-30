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

import com.davils.kide.engine.core.presentation.composable.phoenix.Silhouette
import com.davils.kiro.ui.motion.art.swarm.SwarmFigure
import com.davils.kiro.ui.motion.art.swarm.SwarmPoint
import kotlin.math.abs

private const val FOLD: Float = 0.45f
private const val FLUTTER: Float = 0.07f
private const val HEAD_TONE: Float = 0.35f
private const val TAIL_TONE: Float = 0.65f

internal fun phoenixFigure(silhouette: Silhouette): SwarmFigure {
    val points = silhouette.cells.map { cell ->
        val x = cell.x * 2f - 1f
        SwarmPoint(x = x, y = cell.y * 2f - 1f, z = abs(x) * FOLD, tone = HEAD_TONE + cell.y * TAIL_TONE)
    }
    return SwarmFigure(points = points.mixed(), flutter = FLUTTER)
}
