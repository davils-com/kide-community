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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kide.engine.core.presentation.composable.phoenix.NIGHT
import com.davils.kide.engine.core.presentation.composable.phoenix.silhouetteOf
import com.davils.kide.engine.core.resources.Res
import com.davils.kide.engine.core.resources.phoenix
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.host.MotionCanvas
import com.davils.kiro.ui.motion.input.ArtInputs
import com.davils.kiro.ui.motion.scene.scene
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal val PHOENIX_ASSEMBLY: Duration = 2_900.milliseconds

@Composable
internal fun PhoenixBackdrop(progress: Float, modifier: Modifier = Modifier) {
    val painter = painterResource(Res.drawable.phoenix)
    val phoenix = remember(painter) {
        scene {
            background = NIGHT
            layer(PhoenixArt(silhouetteOf(painter)))
        }
    }
    val assembly = remember { Animatable(initialValue = 0f) }
    val isReduced = Theme.current.motion.isReduced
    LaunchedEffect(progress, isReduced) {
        val _ = assembly.animateTo(targetValue = progress, animationSpec = assemblySpec(isReduced))
    }
    MotionCanvas(scene = phoenix, modifier = modifier, inputs = ArtInputs.None.copy(progress = assembly.value))
}

private fun assemblySpec(isReduced: Boolean): FiniteAnimationSpec<Float> {
    if (isReduced) return snap()
    return tween(durationMillis = PHOENIX_ASSEMBLY.inWholeMilliseconds.toInt(), easing = LinearEasing)
}
