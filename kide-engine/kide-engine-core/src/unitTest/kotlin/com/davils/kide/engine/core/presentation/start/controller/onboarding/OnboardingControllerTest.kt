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

package com.davils.kide.engine.core.presentation.start.controller.onboarding

import com.davils.kide.engine.core.fixture.OnboardingSetup
import com.davils.kide.engine.core.fixture.started
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun OnboardingController.toTheEnd() {
    repeat(OnboardingStep.entries.size) { next() }
}

class OnboardingControllerTest : FunSpec({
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
