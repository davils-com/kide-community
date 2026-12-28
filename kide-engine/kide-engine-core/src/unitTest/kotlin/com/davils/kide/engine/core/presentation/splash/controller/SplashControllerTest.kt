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

import com.davils.kide.engine.core.fixture.TestSplashContext
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.ui.window.splash.Splash
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import java.util.concurrent.atomic.AtomicInteger

private const val NAME: String = "Kide"

private const val HALF: Float = 0.5f

class SplashControllerTest : FunSpec({
    context("the controller of the splash screen") {
        test("follows the start of the application") {
            scoped { scope ->
                val context = TestSplashContext(scope = scope, splash = Splash(name = NAME, progress = 0f))
                val controller = SplashController(context)
                controller.state.value.progress shouldBe 0f
                val later = Splash(name = NAME, progress = HALF)
                context.start.value = SplashStart(later)
                controller.state.first { state -> state.progress == HALF } shouldBe SplashState(later)
            }
        }

        test("counts a start without steps as complete") {
            SplashState(Splash(name = NAME)).progress shouldBe 1f
        }

        test("closes the application") {
            scoped { scope ->
                val closed = AtomicInteger()
                val splash = Splash(name = NAME)
                val context = TestSplashContext(scope = scope, splash = splash, onClose = { closed.incrementAndGet() })
                SplashController(context).close()
                closed.get() shouldBe 1
            }
        }
    }
})
