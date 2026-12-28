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

package com.davils.kide.engine.core.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val PAGE: String = "page"

@OptIn(ExperimentalTestApi::class)
class MainWindowTest : FunSpec({
    context("the main window") {
        test("opens in its size with the phoenix as its icon") {
            runComposeUiTest {
                setContent {
                    rememberMainWindowState().window.size shouldBe MAIN_WINDOW_SIZE
                    val _ = mainWindowOptions().icon.shouldNotBeNull()
                }
            }
        }

        test("starts on the home page") {
            "$HomeRoute" shouldBe "HomeRoute"
            Home.id shouldBe "home"
        }

        test("shows the home page without a controller") {
            runComposeUiTest {
                setContent { Box(modifier = Modifier.testTag(PAGE)) { Home.content(NoController) } }
                onNodeWithTag(PAGE).assertExists()
            }
        }
    }
})
