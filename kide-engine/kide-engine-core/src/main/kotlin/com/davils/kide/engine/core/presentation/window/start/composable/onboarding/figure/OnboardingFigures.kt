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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.presentation.composable.phoenix.Silhouette
import com.davils.kide.engine.core.presentation.composable.phoenix.silhouetteOf
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingState
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingStep
import com.davils.kide.engine.core.resources.Res
import com.davils.kide.engine.core.resources.phoenix
import com.davils.kiro.ui.motion.art.swarm.SwarmFigure
import org.jetbrains.compose.resources.painterResource

internal class OnboardingFigures(silhouette: Silhouette) {
    val phoenix: SwarmFigure = phoenixFigure(silhouette)
    val sun: SwarmFigure = sunFigure()
    val moon: SwarmFigure = moonFigure()
    val eclipse: SwarmFigure = eclipseFigure()
    val globe: SwarmFigure = globeFigure()

    fun figureOf(state: OnboardingState): SwarmFigure {
        if (state.isLeaving) return phoenix
        return when (state.step) {
            OnboardingStep.Welcome -> phoenix
            OnboardingStep.Theme -> skyOf(state.display.scheme.value)
            OnboardingStep.Language -> globe.turnedTo(state.speech.language.value)
        }
    }

    private fun skyOf(scheme: ColorScheme): SwarmFigure = when (scheme) {
        ColorScheme.System -> eclipse
        ColorScheme.Light -> sun
        ColorScheme.Dark -> moon
    }
}

@Composable
internal fun rememberOnboardingFigures(): OnboardingFigures {
    val painter = painterResource(Res.drawable.phoenix)
    return remember(painter) { OnboardingFigures(silhouetteOf(painter)) }
}
