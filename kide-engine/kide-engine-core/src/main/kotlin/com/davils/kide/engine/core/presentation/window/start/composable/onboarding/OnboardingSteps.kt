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

import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingStep
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.steps.Steps
import com.davils.kiro.ui.components.steps.StepsSize
import com.davils.kiro.ui.components.steps.stepsStyle
import com.davils.kiro.ui.core.translation.text

private val WIDEST: Dp = 420.dp

@Composable
internal fun OnboardingSteps(step: OnboardingStep, onShow: (OnboardingStep) -> Unit) {
    val names = OnboardingStep.entries.map { entry -> nameOf(entry).text() }
    Steps(
        current = step.ordinal,
        modifier = Modifier.widthIn(max = WIDEST),
        onCurrentChange = { index -> onShow(OnboardingStep.entries[index]) },
        isLinear = true,
        style = stepsStyle(StepsSize.Sm),
    ) { names.forEach { name -> step(title = name) } }
}

private fun nameOf(step: OnboardingStep): Message {
    val texts = EngineTexts.start.onboarding
    return when (step) {
        OnboardingStep.Welcome -> texts.welcome.step
        OnboardingStep.Theme -> texts.theme.step
        OnboardingStep.Language -> texts.language.step
    }
}
