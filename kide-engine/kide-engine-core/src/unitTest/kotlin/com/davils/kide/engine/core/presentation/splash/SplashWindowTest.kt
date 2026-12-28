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

package com.davils.kide.engine.core.presentation.splash

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.splash.Splash
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class SplashWindowTest : FunSpec({
    context("the window of the splash screen") {
        test("follows the start of the application") {
            runComposeUiTest {
                val start = mutableStateOf(SplashStart(Splash(name = "Kide", version = "1.0.0")))
                setContent {
                    val shown by start
                    ApplicationThemeProvider(theme = Theme.dark()) { SplashWindow(shown) }
                }
                start.value = SplashStart(Splash(name = "Phoenix", version = "1.0.0"))
                onNodeWithText("Phoenix").assertIsDisplayed()
            }
        }

        test("opens in its size with the phoenix as its icon") {
            runComposeUiTest {
                setContent {
                    ApplicationThemeProvider(theme = Theme.dark()) {
                        splashWindowStyle().size shouldBe SPLASH_WINDOW_SIZE
                        val _ = splashWindowIcon().shouldNotBeNull()
                    }
                }
            }
        }
    }
})
