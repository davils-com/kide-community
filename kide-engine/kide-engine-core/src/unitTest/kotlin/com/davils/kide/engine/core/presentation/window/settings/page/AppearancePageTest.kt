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

package com.davils.kide.engine.core.presentation.window.settings.page

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.fixture.controller.appearanceControllerOf
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.window.settings.controller.appearance.AppearanceController
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val ENFORCED: String = "Set by your administrator"

private const val INCREASE: String = "Increase"

private const val QUESTION: String = "Are you sure?"

private const val RESET: String = "Restore defaults"

private const val WIDER: Float = 1.25f

private const val LARGER: Float = 15f / 14f

private fun controllerOf(source: AppearanceMock): AppearanceController =
    appearanceControllerOf(AppearanceRepository(source))

@OptIn(ExperimentalTestApi::class)
class AppearancePageTest : FunSpec({
    context("the page of the look") {
        test("changes the font size and the scale and takes both back") {
            val source = AppearanceMock()
            val controller = controllerOf(source)
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithContentDescription(INCREASE).performClick()
                    waitUntil { source.records.current().textScale == LARGER }
                    onNodeWithText("100%").performClick()
                    onNodeWithText("125%").performClick()
                    waitUntil { source.records.current().interfaceScale == WIDER }
                    onNodeWithText(RESET).performClick()
                    onNodeWithText("Reset").performClick()
                    waitUntil { source.records.current() == AppearanceRecord(textScale = 1f, interfaceScale = 1f) }
                }
            }
        }

        test("asks first and keeps everything when the user changes their mind") {
            val record = AppearanceRecord(textScale = 1f, interfaceScale = WIDER)
            val source = AppearanceMock(record)
            val controller = controllerOf(source)
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithText(RESET).performClick()
                    onNodeWithText(QUESTION).assertIsDisplayed()
                    source.records.current() shouldBe record
                    onNodeWithText("Cancel").performClick()
                    onNodeWithText(QUESTION).assertDoesNotExist()
                    source.records.current() shouldBe record
                }
            }
        }

        test("offers the way back below every setting and says what it applies to") {
            val controller = controllerOf(AppearanceMock())
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    val button = onNodeWithText(RESET).getBoundsInRoot()
                    val last = onNodeWithText("Interface scale").getBoundsInRoot()
                    val hint = onNodeWithText("Applies to every setting on this page.").getBoundsInRoot()
                    button.top shouldBeGreaterThan last.bottom
                    hint.top shouldBeGreaterThan button.bottom
                }
            }
        }

        test("switches between light and dark") {
            val source = AppearanceMock()
            val controller = controllerOf(source)
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithText("System").assertIsSelected()
                    onNodeWithText("Dark").performClick()
                    waitUntil { source.records.current().mode == ColorMode.Dark }
                    onNodeWithText("Dark").assertIsSelected()
                    onNodeWithText("Light").performClick()
                    waitUntil { source.records.current().mode == ColorMode.Light }
                    onNodeWithText("Dark").assertIsNotSelected()
                }
            }
        }

        test("shows a scale that is none of the choices") {
            val source = AppearanceMock(AppearanceRecord(textScale = 1f, interfaceScale = 1.33f))
            val controller = controllerOf(source)
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithText("133%").assertIsDisplayed()
                }
            }
        }

        test("locks what an administrator enforces and says so") {
            val record = AppearanceRecord(textScale = 1f, interfaceScale = 1f, isTextScaleEnforced = true)
            val controller = controllerOf(AppearanceMock(record))
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithText(ENFORCED).assertIsDisplayed()
                    onNodeWithContentDescription(INCREASE).assertIsNotEnabled()
                }
            }
        }

        test("says that a change was not saved") {
            val source = AppearanceMock(isWritable = false)
            val controller = controllerOf(source)
            started(controller) {
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { AppearancePage(controller) } }
                    onNodeWithContentDescription(INCREASE).performClick()
                    waitUntil { controller.state.value.isFailed }
                    onNodeWithText("The setting could not be saved").assertIsDisplayed()
                    source.records.current().textScale shouldBe 1f
                }
            }
        }
    }
})
