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

package com.davils.kide.engine.core.presentation.splash.page

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.domain.model.Product
import com.davils.kide.engine.core.presentation.splash.controller.SplashController
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.splash.Splash
import com.davils.kiro.ui.window.splash.SplashStep
import com.davils.kiro.ui.window.splash.SplashStepStatus
import io.kotest.core.spec.style.FunSpec

private const val STEP: String = "Opening the log"

private val splash: Splash = Splash(
    name = Product.NAME,
    edition = Product.edition.label,
    vendor = Product.VENDOR,
    copyright = Product.COPYRIGHT,
    steps = listOf(SplashStep(id = "log", label = STEP, status = SplashStepStatus.Running)),
)

@OptIn(ExperimentalTestApi::class)
class SplashPageTest : FunSpec({
    context("the page of the splash screen") {
        test("shows the phoenix, the name, the edition, the vendor, the copyright and the running step") {
            runComposeUiTest {
                val controller = SplashController(splash = splash, onClose = {})
                setContent { ApplicationThemeProvider(theme = Theme.dark()) { SplashPage(controller) } }
                onNodeWithContentDescription(Product.NAME).assertIsDisplayed()
                listOf(Product.NAME, "Community", Product.VENDOR, Product.COPYRIGHT, STEP).forEach { text ->
                    onNodeWithText(text).assertIsDisplayed()
                }
            }
        }
    }
})
