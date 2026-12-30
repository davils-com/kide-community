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

package com.davils.kide.engine.core.presentation.window.start.page

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.start.composable.onboarding.LanguageStep
import com.davils.kide.engine.core.presentation.window.start.composable.onboarding.OnboardingFooter
import com.davils.kide.engine.core.presentation.window.start.composable.onboarding.ThemeStep
import com.davils.kide.engine.core.presentation.window.start.composable.onboarding.WelcomeStep
import com.davils.kide.engine.core.presentation.window.start.composable.onboarding.stage.OnboardingStage
import com.davils.kide.engine.core.presentation.window.start.composable.onboarding.stage.STAGE
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingState
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingStep
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.reveal.Reveal

private val WIDEST: Dp = 500.dp

@Composable
internal fun OnboardingPage(controller: OnboardingController) {
    val state by controller.state.collectAsState()
    Reveal(key = Theme.current.colors, modifier = Modifier.fillMaxSize()) {
        OnboardingStage(state = state, onLeft = controller::leave) {
            OnboardingDesk(state = state, controller = controller)
        }
    }
}

@Composable
private fun OnboardingDesk(state: OnboardingState, controller: OnboardingController) {
    val spacing = Theme.current.spacing
    val presence by animateFloatAsState(targetValue = 0f.takeIf { state.isLeaving } ?: 1f)
    Column(
        modifier = Modifier
            .graphicsLayer { alpha = presence }
            .fillMaxSize()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = STAGE.width)
            .fillMaxWidth()
            .padding(horizontal = spacing(steps = 16f), vertical = spacing(steps = 8f)),
        verticalArrangement = Arrangement.spacedBy(spacing(steps = 6f)),
    ) {
        Box(modifier = Modifier.weight(1f).widthIn(max = WIDEST), contentAlignment = Alignment.CenterStart) {
            key(state.step) { StepContent(state = state, controller = controller) }
        }
        OnboardingFooter(step = state.step, controller = controller)
    }
}

@Composable
private fun StepContent(state: OnboardingState, controller: OnboardingController) {
    when (state.step) {
        OnboardingStep.Welcome -> WelcomeStep()
        OnboardingStep.Theme -> ThemeStep(state = state, onChoose = controller::recolor)
        OnboardingStep.Language -> LanguageStep(state = state, onChoose = controller::speak)
    }
}
