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

package com.davils.kide.engine.core.presentation.settings.page

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.domain.usecase.ResetDisplay
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.settings.controller.appearance.AppearanceController
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope

private const val ENFORCED: String = "Set by your administrator"

private const val INCREASE: String = "Increase"

private const val WIDER: Float = 1.25f

private const val LARGER: Float = 15f / 14f

private fun controllerOf(source: AppearanceMock, scope: CoroutineScope): AppearanceController {
    val repository = AppearanceRepository(source)
    return AppearanceController(repository = repository, resetDisplay = ResetDisplay(repository), scope = scope)
}

@OptIn(ExperimentalTestApi::class)
class AppearancePageTest : FunSpec({
    context("the page of the look") {
        test("changes the font size and the scale and takes both back") {
            scoped { scope ->
                val source = AppearanceMock()
                val controller = controllerOf(source = source, scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithContentDescription(INCREASE).performClick()
                    waitUntil { source.current().textScale == LARGER }
                    onNodeWithText("100%").performClick()
                    onNodeWithText("125%").performClick()
                    waitUntil { source.current().interfaceScale == WIDER }
                    onNodeWithText("Restore defaults").performClick()
                    waitUntil { source.current() == AppearanceRecord(textScale = 1f, interfaceScale = 1f) }
                }
            }
        }

        test("shows a scale that is none of the choices") {
            scoped { scope ->
                val source = AppearanceMock(AppearanceRecord(textScale = 1f, interfaceScale = 1.33f))
                val controller = controllerOf(source = source, scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithText("133%").assertIsDisplayed()
                }
            }
        }

        test("locks what an administrator enforces and says so") {
            scoped { scope ->
                val record = AppearanceRecord(textScale = 1f, interfaceScale = 1f, isTextScaleEnforced = true)
                val controller = controllerOf(source = AppearanceMock(record), scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithText(ENFORCED).assertIsDisplayed()
                    onNodeWithContentDescription(INCREASE).assertIsNotEnabled()
                }
            }
        }

        test("says that a change was not saved") {
            scoped { scope ->
                val source = AppearanceMock(isWritable = false)
                val controller = controllerOf(source = source, scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithContentDescription(INCREASE).performClick()
                    waitUntil { controller.state.value.isFailed }
                    onNodeWithText("The setting could not be saved").assertIsDisplayed()
                    source.current().textScale shouldBe 1f
                }
            }
        }
    }
})
