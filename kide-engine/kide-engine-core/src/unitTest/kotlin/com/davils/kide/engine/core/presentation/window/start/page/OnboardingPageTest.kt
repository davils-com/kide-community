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

package com.davils.kide.engine.core.presentation.window.start.page

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.fixture.OnboardingSetup
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.showing
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val NEXT: String = "Next"
private const val FINISH: String = "Get started"
private const val GERMAN: String = "Deutsch"
private const val DARK: String = "Dark"
private const val BACK: String = "Back"
private const val SKIP: String = "Skip"
private const val SECOND: Long = 1_000L
private const val PATIENCE: Long = 10_000L
private const val FRAMES: Int = 3

private suspend fun shown(setup: OnboardingSetup, test: ComposeUiTest.() -> Unit) {
    started(setup.controller) { showing(page = { OnboardingPage(setup.controller) }, test = test) }
}

@OptIn(ExperimentalTestApi::class)
class OnboardingPageTest : FunSpec({
    context("the setup") {
        test("goes from the welcome to the theme and the language with nothing but Enter") {
            val setup = OnboardingSetup()
            shown(setup) {
                onNodeWithText("Welcome to Kide").assertIsDisplayed()
                countOf(BACK) shouldBe 0
                listOf("Light or dark?", "Which language do you want to use?").forEach { title ->
                    onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
                    awaitText(title)
                }
                onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
                waitUntil(timeoutMillis = PATIENCE) { setup.isCompleted() }
            }
        }

        test("applies a choice at once and goes back without losing it") {
            val setup = OnboardingSetup()
            shown(setup) {
                onNodeWithText(NEXT).performClick()
                onNodeWithText(DARK).performClick()
                waitUntil(timeoutMillis = PATIENCE) { setup.mode() == ColorMode.Dark }
                onNodeWithText(NEXT).performClick()
                onNodeWithText(GERMAN).performClick()
                waitUntil(timeoutMillis = PATIENCE) { setup.language() == "de" }
                onNodeWithText("Same as the system").performClick()
                waitUntil(timeoutMillis = PATIENCE) { setup.language() == null }
                onNodeWithText(BACK).performClick()
                onNode(isSelectable() and hasText(DARK)).assertIsSelected()
                onNode(hasText("Welcome") and hasClickAction()).performClick()
                awaitText("Welcome to Kide")
                setup.isCompleted() shouldBe false
            }
        }

        test("takes every click while the symbols still fly") {
            val setup = OnboardingSetup()
            shown(setup) {
                mainClock.autoAdvance = false
                listOf(NEXT, NEXT, BACK, NEXT).forEach { label ->
                    onNodeWithText(label).performClick()
                    mainClock.advanceTimeByFrame()
                }
                onNodeWithText(GERMAN).performClick()
                mainClock.advanceTimeByFrame()
                setup.language() shouldBe "de"
                onNodeWithText(FINISH).performClick()
                setup.isKept() shouldBe true
                setup.isCompleted() shouldBe false
            }
        }

        test("has the way on at the right and can be skipped from the first step") {
            val setup = OnboardingSetup()
            shown(setup) {
                val skip = onNodeWithText(SKIP).fetchSemanticsNode()
                val next = onNodeWithText(NEXT).fetchSemanticsNode()
                val page = onRoot().fetchSemanticsNode()
                next.positionInRoot.x shouldBeGreaterThan skip.positionInRoot.x
                next.positionInRoot.x shouldBeGreaterThan page.size.width / 2f
                onNodeWithText(SKIP).performClick()
                waitUntil(timeoutMillis = PATIENCE) { setup.isCompleted() }
                setup.mode() shouldBe ColorMode.System
            }
        }

        test("is over within a second") {
            val setup = OnboardingSetup()
            shown(setup) {
                repeat(2) { onNodeWithText(NEXT).performClick() }
                awaitText(FINISH)
                mainClock.autoAdvance = false
                onNodeWithText(FINISH).performClick()
                mainClock.advanceTimeBy(SECOND)
                setup.isCompleted() shouldBe true
            }
        }

        test("shows everything at once where the user asks for less motion") {
            val theme = Theme.dark()
            val calm = theme.copy(motion = theme.motion.copy(isReduced = true))
            val setup = OnboardingSetup()
            started(setup.controller) {
                showing(theme = calm, page = { OnboardingPage(setup.controller) }) {
                    mainClock.autoAdvance = false
                    repeat(2) {
                        onNodeWithText(NEXT).performClick()
                        repeat(FRAMES) { mainClock.advanceTimeByFrame() }
                    }
                    onNodeWithText("Which language do you want to use?").assertIsDisplayed()
                    onNodeWithText(FINISH).performClick()
                    repeat(FRAMES) { mainClock.advanceTimeByFrame() }
                    setup.isCompleted() shouldBe true
                }
            }
        }

        test("keeps every control in a narrow window and from right to left") {
            val narrow = DpSize(width = 640.dp, height = 560.dp)
            val setup = OnboardingSetup()
            started(setup.controller) {
                showing(
                    page = {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Box(modifier = Modifier.size(narrow)) { OnboardingPage(setup.controller) }
                        }
                    },
                ) {
                    repeat(2) { onNodeWithText(NEXT).performClick() }
                    awaitText(FINISH)
                    listOf(BACK, SKIP, FINISH).forEach { label -> onNodeWithText(label).assertIsDisplayed() }
                    onNodeWithText(GERMAN).performClick()
                    waitUntil(timeoutMillis = PATIENCE) { setup.language() == "de" }
                }
            }
        }

        test("says that a choice was not saved, and what an administrator decided") {
            val record = LanguageRecord(chosen = "pl", languages = EngineLanguages.all, isEnforced = true)
            val appearance = AppearanceMock(isWritable = false)
            val setup = OnboardingSetup(appearance = appearance, language = LanguageMock(record))
            shown(setup) {
                onNodeWithText(NEXT).performClick()
                onNodeWithText(DARK).performClick()
                awaitText("The setting could not be saved")
                onNodeWithText(NEXT).performClick()
                awaitText("Set by your administrator")
                countOf("The setting could not be saved") shouldBe 0
                onNode(isSelectable() and hasText(GERMAN)).assertIsNotEnabled()
            }
        }
    }
})
