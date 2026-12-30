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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.fixture.OnboardingSetup
import com.davils.kide.engine.core.presentation.composable.phoenix.silhouetteOf
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingState
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingStep
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.ui.motion.art.swarm.SwarmFigure
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.floats.shouldBeBetween
import io.kotest.matchers.shouldBe
import kotlin.time.Duration

private val FIGURES: OnboardingFigures = OnboardingFigures(silhouetteOf(ColorPainter(Color.Black)))

private fun stateAt(
    step: OnboardingStep,
    scheme: ColorScheme = ColorScheme.System,
    tag: String? = null,
): OnboardingState {
    val setup = OnboardingSetup()
    val state = setup.controller.state.value
    return state.copy(
        step = step,
        display = state.display.copy(scheme = Setting(value = scheme, isEnforced = false)),
        speech = state.speech.copy(language = Setting(value = tag, isEnforced = false)),
    )
}

private fun globeFor(tag: String?): SwarmFigure = FIGURES.figureOf(stateAt(step = OnboardingStep.Language, tag = tag))

class OnboardingFiguresTest : FunSpec({
    context("the figure of the setup") {
        test("is the phoenix at the welcome and when it leaves") {
            val language = stateAt(OnboardingStep.Language)
            FIGURES.figureOf(stateAt(OnboardingStep.Welcome)) shouldBe FIGURES.phoenix
            FIGURES.figureOf(language.copy(isLeaving = true)) shouldBe FIGURES.phoenix
        }

        test("shows the chosen look in the sky") {
            val shown = ColorScheme.entries.associateWith { scheme ->
                FIGURES.figureOf(stateAt(step = OnboardingStep.Theme, scheme = scheme))
            }
            shown[ColorScheme.Light] shouldBe FIGURES.sun
            shown[ColorScheme.Dark] shouldBe FIGURES.moon
            shown[ColorScheme.System] shouldBe FIGURES.eclipse
        }

        test("stays within its space") {
            val points = listOf(FIGURES.phoenix, FIGURES.sun, FIGURES.moon, FIGURES.eclipse, FIGURES.globe)
                .flatMap { figure -> figure.points }
            points.shouldNotBeEmpty()
            points.flatMap { point -> listOf(point.x, point.y, point.z) }.forEach { place ->
                place.shouldBeBetween(a = -1f, b = 1f, tolerance = 0.001f)
            }
        }

        test("turns the globe to the region of a language and lets it spin without one") {
            globeFor(null).spin.isFinite() shouldBe true
            globeFor("tlh").symbols shouldBe null
            val german = globeFor("de")
            german.spin shouldBe Duration.INFINITE
            globeFor("de-AT") shouldBe german
        }

        test("knows every language of the engine") {
            EngineLanguages.all.filter { language -> regionOf(language.tag.toString()) == null } shouldBe emptyList()
        }
    }
})
