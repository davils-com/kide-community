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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme

private const val STEP_MILLIS: Int = 70
private const val RISE_MILLIS: Int = 420

private val RISE: Dp = 18.dp

@Composable
internal fun Modifier.entering(order: Int): Modifier {
    val motion = Theme.current.motion
    val isReduced = motion.isReduced
    val progress = remember { Animatable(initialValue = 0f) }
    LaunchedEffect(progress) {
        val _ = progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = RISE_MILLIS,
                delayMillis = order * STEP_MILLIS,
                easing = motion.easings.standard,
            ),
        )
    }
    if (isReduced) return this
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * RISE.toPx()
    }
}
