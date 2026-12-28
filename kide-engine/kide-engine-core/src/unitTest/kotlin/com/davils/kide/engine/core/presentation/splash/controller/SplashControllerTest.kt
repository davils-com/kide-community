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

package com.davils.kide.engine.core.presentation.splash.controller

import com.davils.kiro.ui.window.splash.Splash
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.util.concurrent.atomic.AtomicInteger

private const val NAME: String = "Kide"

private const val HALF: Float = 0.5f

class SplashControllerTest : FunSpec({
    context("the controller of the splash screen") {
        test("holds the start it was given last") {
            val controller = SplashController(splash = Splash(name = NAME, progress = 0f), onClose = {})
            controller.state.value.progress shouldBe 0f
            val later = Splash(name = NAME, progress = HALF)
            controller.follow(later)
            controller.state.value shouldBe SplashState(later)
            controller.state.value.progress shouldBe HALF
        }

        test("counts a start without steps as complete") {
            SplashState(Splash(name = NAME)).progress shouldBe 1f
        }

        test("closes what it was made for") {
            val closed = AtomicInteger()
            val controller = SplashController(splash = Splash(name = NAME), onClose = { closed.incrementAndGet() })
            controller.close()
            closed.get() shouldBe 1
        }
    }
})
