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

package com.davils.kide.engine.core.presentation.start.page

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.start.controller.onboarding.OnboardingState
import com.davils.kide.engine.core.presentation.start.controller.onboarding.OnboardingStep
import com.davils.kide.engine.core.presentation.start.page.onboarding.LanguageStep
import com.davils.kide.engine.core.presentation.start.page.onboarding.OnboardingSteps
import com.davils.kide.engine.core.presentation.start.page.onboarding.ThemeStep
import com.davils.kide.engine.core.presentation.start.page.onboarding.WelcomeStep
import com.davils.kide.engine.core.presentation.start.page.onboarding.stage.OnboardingStage
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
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
            .padding(horizontal = spacing(steps = 16f), vertical = spacing(steps = 8f)),
        verticalArrangement = Arrangement.spacedBy(spacing(steps = 6f)),
    ) {
        Box(modifier = Modifier.weight(1f).widthIn(max = WIDEST), contentAlignment = Alignment.CenterStart) {
            key(state.step) { StepContent(state = state, controller = controller) }
        }
        OnboardingButtons(step = state.step, onBack = controller::back, onNext = controller::next)
        OnboardingSteps(step = state.step, onShow = controller::show)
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

@Composable
private fun OnboardingButtons(step: OnboardingStep, onBack: () -> Unit, onNext: () -> Unit) {
    val texts = EngineTexts.start.onboarding
    val focus = remember { FocusRequester() }
    val next = texts.finish.takeIf { step.isLast } ?: texts.next
    LaunchedEffect(focus) { val _ = focus.requestFocus() }
    Row(horizontalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 2f))) {
        Button(onClick = onNext, modifier = Modifier.focusRequester(focus), size = ButtonSize.Lg) { Text(next.text()) }
        if (!step.isFirst) {
            Button(onClick = onBack, variant = ButtonVariant.Ghost, size = ButtonSize.Lg) { Text(texts.back.text()) }
        }
    }
}
