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

package com.davils.kide.engine.core.splash

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.ENGINE_NAME
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.splash.Splash
import com.davils.kiro.ui.window.splash.SplashStep
import com.davils.kiro.ui.window.splash.SplashStepStatus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val STEP: String = "Opening the log"

private val splash: Splash = Splash(
    name = ENGINE_NAME,
    edition = EDITION,
    vendor = VENDOR,
    copyright = COPYRIGHT,
    steps = listOf(SplashStep(id = "log", label = STEP, status = SplashStepStatus.Running)),
)

@OptIn(ExperimentalTestApi::class)
class SplashContentTest : FunSpec({
    context("the splash screen") {
        test("shows the phoenix, the name, the edition, the vendor, the copyright and the running step") {
            runComposeUiTest {
                setContent { ApplicationThemeProvider(theme = Theme.dark()) { SplashContent(SplashStart(splash)) } }
                onNodeWithContentDescription(ENGINE_NAME).assertIsDisplayed()
                listOf(ENGINE_NAME, EDITION, VENDOR, COPYRIGHT, STEP).forEach { text ->
                    onNodeWithText(text).assertIsDisplayed()
                }
            }
        }

        test("fills a window of the size its content is made for") {
            runComposeUiTest {
                setContent {
                    ApplicationThemeProvider(theme = Theme.dark()) {
                        engineSplashWindowStyle().size shouldBe SPLASH_SIZE
                        engineSplashStyle().size shouldBe SPLASH_SIZE
                    }
                }
            }
        }
    }
})
