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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.davils.kide.engine.core.presentation.composable.phoenix.NIGHT
import com.davils.kiro.ui.core.Theme
import kotlin.math.hypot

private const val DAWN_MILLIS: Int = 850
private const val EDGE: Float = 0.72f
private const val LEAST: Float = 0.001f

@Composable
internal fun NightSky(center: Offset, isOver: Boolean) {
    val motion = Theme.current.motion
    val isPassed = isOver || motion.isReduced
    val day by animateFloatAsState(
        targetValue = 1f.takeIf { isPassed } ?: 0f,
        animationSpec = tween(durationMillis = DAWN_MILLIS, easing = motion.easings.standard),
    )
    if (day >= 1f) return
    Canvas(modifier = Modifier.fillMaxSize()) {
        val middle = Offset(x = center.x * size.width, y = center.y * size.height)
        val reach = hypot(x = size.width, y = size.height) / EDGE * day.coerceAtLeast(LEAST)
        val dawn = Brush.radialGradient(EDGE to Color.Transparent, 1f to NIGHT, center = middle, radius = reach)
        drawRect(dawn)
    }
}
