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

package com.davils.kide.engine.core.data.service

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.engine.core.data.repository.OnboardingRepository
import com.davils.kide.engine.core.fixture.running
import com.davils.kiro.application.core.Application
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private val ONBOARDING: AddonId = AddonId("com.davils.kide.onboarding")

private fun Application.setup(): OnboardingRepository {
    val addons = host.addons
    return addons.find(ONBOARDING, OnboardingRepository::class).shouldNotBeNull()
}

class OnboardingServiceTest : FunSpec({
    context("the end of the setup") {
        test("is kept at once, but shows the next page only when the phoenix is gone") {
            val root = tempdir()
            running(root) { application ->
                val setup = application.setup()
                setup.due.current() shouldBe true
                setup.keep()
                setup.due.current() shouldBe true
                setup.complete()
                setup.due.changes.first { isDue -> !isDue }
            }
            running(root) { application -> application.setup().due.current() shouldBe false }
        }

        test("does not come back when the program ends before the phoenix is gone") {
            val root = tempdir()
            running(root) { application -> application.setup().keep() }
            running(root) { application -> application.setup().due.current() shouldBe false }
        }

        test("stays reached when it is kept after that") {
            running(tempdir()) { application ->
                val setup = application.setup()
                setup.complete()
                setup.keep()
                setup.due.changes.first { isDue -> !isDue }
            }
        }
    }
})
