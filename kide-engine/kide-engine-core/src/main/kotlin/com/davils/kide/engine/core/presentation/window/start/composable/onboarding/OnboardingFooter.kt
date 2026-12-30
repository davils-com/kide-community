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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingStep
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text

private val ONE_LINE: Dp = 800.dp

@Composable
internal fun OnboardingFooter(step: OnboardingStep, controller: OnboardingController) {
    val spacing = Theme.current.spacing
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        when (maxWidth >= ONE_LINE) {
            true -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f)) { OnboardingSteps(step = step, onShow = controller::show) }
                    OnboardingButtons(step = step, controller = controller)
                }
            }

            false -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing(steps = 6f)),
                ) {
                    OnboardingSteps(step = step, onShow = controller::show)
                    OnboardingButtons(step = step, controller = controller, modifier = Modifier.align(Alignment.End))
                }
            }
        }
    }
}

@Composable
private fun OnboardingButtons(step: OnboardingStep, controller: OnboardingController, modifier: Modifier = Modifier) {
    val texts = EngineTexts.start.onboarding
    val focus = remember { FocusRequester() }
    val next = texts.finish.takeIf { step.isLast } ?: texts.next
    LaunchedEffect(focus) { val _ = focus.requestFocus() }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 2f))) {
        if (!step.isFirst) {
            Button(onClick = controller::back, variant = ButtonVariant.Ghost, size = ButtonSize.Lg) {
                Text(texts.back.text())
            }
        }
        Button(onClick = controller::skip, variant = ButtonVariant.Ghost, size = ButtonSize.Lg) {
            Text(texts.skip.text())
        }
        Button(onClick = controller::next, modifier = Modifier.focusRequester(focus), size = ButtonSize.Lg) {
            Text(next.text())
        }
    }
}
