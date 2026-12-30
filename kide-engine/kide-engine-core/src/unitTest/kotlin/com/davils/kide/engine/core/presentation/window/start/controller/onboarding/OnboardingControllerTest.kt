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

package com.davils.kide.engine.core.presentation.window.start.controller.onboarding

import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.fixture.OnboardingSetup
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun OnboardingController.toTheEnd() {
    repeat(OnboardingStep.entries.size) { next() }
}

class OnboardingControllerTest : FunSpec({
    context("skipping") {
        test("ends the setup with the defaults, whatever was tried out before") {
            val setup = OnboardingSetup()
            started(setup.controller) {
                setup.controller.next()
                setup.controller.recolor(ColorScheme.Dark)
                setup.controller.skip()
                setup.controller.state.value.isLeaving shouldBe true
                setup.isKept() shouldBe true
                setup.mode() shouldBe ColorMode.System
                setup.language() shouldBe null
            }
            setup.isCompleted() shouldBe true
        }

        test("keeps what a step before it settled") {
            val setup = OnboardingSetup()
            started(setup.controller) {
                setup.controller.next()
                setup.controller.recolor(ColorScheme.Dark)
                setup.controller.next()
                setup.controller.speak("de")
                setup.controller.skip()
                setup.mode() shouldBe ColorMode.Dark
                setup.language() shouldBe null
            }
        }

        test("leaves alone what an administrator decided") {
            val record = LanguageRecord(chosen = "pl", languages = EngineLanguages.all, isEnforced = true)
            val setup = OnboardingSetup(language = LanguageMock(record))
            started(setup.controller) {
                setup.controller.skip()
                setup.language() shouldBe "pl"
            }
        }
    }

    context("the last step") {
        test("keeps the end before the phoenix leaves and goes on after it") {
            val setup = OnboardingSetup()
            started(setup.controller) {
                setup.controller.toTheEnd()
                setup.controller.state.value.isLeaving shouldBe true
                setup.isKept() shouldBe true
                setup.isCompleted() shouldBe false
                setup.controller.leave()
                setup.isCompleted() shouldBe true
            }
        }

        test("is over as well when the window closes while the phoenix leaves") {
            val setup = OnboardingSetup()
            started(setup.controller) { setup.controller.toTheEnd() }
            setup.isCompleted() shouldBe true
        }

        test("is not over when the window closes before it") {
            val setup = OnboardingSetup()
            started(setup.controller) { setup.controller.next() }
            setup.isKept() shouldBe false
            setup.isCompleted() shouldBe false
        }
    }
})
