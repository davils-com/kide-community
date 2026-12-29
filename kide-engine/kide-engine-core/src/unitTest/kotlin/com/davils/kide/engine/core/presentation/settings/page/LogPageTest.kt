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
import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.settings.controller.log.LogController
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import kotlin.time.Duration.Companion.days

private val record: LogRecord = LogRecord(
    level = LogLevel.Info,
    file = LogFileRecord(location = "/logs/kide.log", maxAge = 30.days, maxTotalSize = null),
)

@OptIn(ExperimentalTestApi::class)
class LogPageTest : FunSpec({
    context("the page of the log") {
        test("changes the level and shows where the log is") {
            scoped { scope ->
                val source = LogMock(record)
                val controller = LogController(repository = LogRepository(source), scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { LogPage(controller) } }
                    onNodeWithText("/logs/kide.log").assertIsDisplayed()
                    onNodeWithText("No limit").assertIsDisplayed()
                    onNodeWithText("Information").performClick()
                    onNodeWithText("Debugging").performClick()
                    waitUntil { source.current().level == LogLevel.Debug }
                }
            }
        }

        test("says that nothing is saved without a file, and that its settings are unreadable") {
            scoped { scope ->
                val source = LogMock(LogRecord(level = LogLevel.Info, file = null, isDegraded = true))
                val controller = LogController(repository = LogRepository(source), scope = scope)
                runComposeUiTest {
                    setContent { ApplicationThemeProvider(theme = Theme.dark()) { LogPage(controller) } }
                    onNodeWithText("The log is not written to a file.", substring = true).assertIsDisplayed()
                    onNodeWithText("The settings of the log cannot be read.", substring = true).assertIsDisplayed()
                }
            }
        }
    }
})
