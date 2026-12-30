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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.DpSize
import com.davils.kide.engine.core.presentation.window.start.composable.onboarding.figure.rememberOnboardingFigures
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingState
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.motion.art.swarm.Swarm
import com.davils.kiro.ui.motion.art.swarm.SwarmFigure

private const val FRAMES_BEFORE: Int = 3
private const val DESK_MILLIS: Int = 260

@Composable
internal fun OnboardingStage(state: OnboardingState, onLeft: () -> Unit, content: @Composable () -> Unit) {
    val figures = rememberOnboardingFigures()
    val first = StageAct.Play.takeIf { Theme.current.motion.isReduced } ?: StageAct.Arrival
    var act by remember { mutableStateOf(first) }
    var settled by remember { mutableStateOf<SwarmFigure?>(null) }
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Theme.current.colors.surface.canvas)) {
        val stage = DpSize(width = maxWidth, height = maxHeight)
        val direction = LocalLayoutDirection.current
        val origin = placeOf(act = StageAct.Arrival, stage = stage, direction = direction)
        val place = placeOf(act = act, stage = stage, direction = direction)
        val figure = figures.figureOf(state).at(place)
        LaunchedEffect(Unit) {
            repeat(FRAMES_BEFORE) { withFrameNanos {} }
            act = StageAct.Play
        }
        LaunchedEffect(state.isLeaving) {
            if (state.isLeaving && settled == figure) act = StageAct.Departure
        }
        val presence by animateFloatAsState(
            targetValue = 0f.takeIf { act == StageAct.Arrival } ?: 1f,
            animationSpec = tween(durationMillis = DESK_MILLIS, delayMillis = DESK_MILLIS),
        )
        NightSky(center = origin.center, isOver = act != StageAct.Arrival)
        Swarm(
            figure = figure,
            modifier = Modifier.fillMaxSize(),
            style = stageStyle(act = act, isWide = maxWidth >= WIDE, isLeaving = state.isLeaving),
            background = Color.Transparent,
            onArrive = { arrived ->
                settled = arrived
                val isGathered = state.isLeaving && arrived == figure
                if (isGathered && act == StageAct.Departure) onLeft()
                if (isGathered) act = StageAct.Departure
            },
        ) { Box(modifier = Modifier.graphicsLayer { alpha = presence }) { content() } }
    }
}
