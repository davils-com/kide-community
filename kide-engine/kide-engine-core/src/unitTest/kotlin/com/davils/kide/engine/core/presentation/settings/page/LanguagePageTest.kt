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
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.settings.controller.language.LanguageController
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec

private const val SYSTEM: String = "Same as the system"

@OptIn(ExperimentalTestApi::class)
class LanguagePageTest : FunSpec({
    context("the page of the language") {
        test("chooses a language and goes back to the one of the system") {
            scoped { scope ->
                val source = LanguageMock(LanguageRecord(chosen = null, languages = EngineLanguages.all))
                val controller = LanguageController(repository = LanguageRepository(source), scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { LanguagePage(controller) } }
                    onNodeWithText(SYSTEM).performClick()
                    onNodeWithText("Deutsch").performClick()
                    waitUntil { source.current().chosen == "de" }
                    onNodeWithText("Deutsch").performClick()
                    onNodeWithText(SYSTEM).performClick()
                    waitUntil { source.current().chosen == null }
                }
            }
        }

        test("marks a draft and locks what an administrator enforces") {
            scoped { scope ->
                val record = LanguageRecord(chosen = "pl", languages = EngineLanguages.all, isEnforced = true)
                val repository = LanguageRepository(LanguageMock(record))
                val controller = LanguageController(repository = repository, scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { LanguagePage(controller) } }
                    onNodeWithText("polski (draft)").assertIsDisplayed()
                    onNodeWithText("Set by your administrator").assertIsDisplayed()
                }
            }
        }
    }
})
