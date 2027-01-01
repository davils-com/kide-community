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

package com.davils.kide.engine.core.presentation.window.splash.page

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.fixture.TestSplashContext
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.window.splash.controller.SplashController
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.splash.Splash
import com.davils.kiro.ui.window.splash.SplashStep
import com.davils.kiro.ui.window.splash.SplashStepStatus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull

private const val STEP: String = "Opening the log"

private const val COPYRIGHT: String = "Copyright © 2026 Davils"

private const val FAILURE: String = "Kide could not start"

private val splash: Splash = Splash(
    name = Product.NAME,
    edition = Product.edition.label,
    vendor = Product.VENDOR,
    steps = listOf(SplashStep(id = "log", label = STEP, status = SplashStepStatus.Running)),
)

@OptIn(ExperimentalTestApi::class)
class SplashPageTest : FunSpec({
    context("the page of the splash screen") {
        test("shows the logo of the vendor, the name, the edition, the vendor, the copyright and the running step") {
            val controller = SplashController(TestSplashContext(splash = splash))
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { SplashPage(controller) } }
                    onNodeWithContentDescription(Product.VENDOR).assertIsDisplayed()
                    listOf(Product.NAME, "Community", Product.VENDOR, COPYRIGHT, STEP).forEach { text ->
                        onNodeWithText(text).assertIsDisplayed()
                    }
                }
            }
        }

        test("speaks the language of the application") {
            val turkish = EngineLanguages.find(LanguageTag.of("tr")).shouldNotBeNull()
            val theme = Theme.dark().copy(formats = Formats(language = turkish, isDraftAllowed = true))
            val controller = SplashController(TestSplashContext(splash = splash))
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = theme) { SplashPage(controller) } }
                    onNodeWithText("Telif hakkı © 2026 Davils").assertIsDisplayed()
                }
            }
        }

        test("follows the state of its controller") {
            val context = TestSplashContext(splash = splash)
            val controller = SplashController(context)
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { SplashPage(controller) } }
                    onNodeWithText(STEP).assertIsDisplayed()
                    context.start.value = SplashStart(Splash(name = Product.NAME, failure = FAILURE))
                    waitUntil { controller.state.value.splash.isFailed }
                    onNodeWithText(FAILURE).assertIsDisplayed()
                }
            }
        }
    }
})
