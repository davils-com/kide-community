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

package com.davils.kide.engine.core.presentation.window

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW_SIZE
import com.davils.kide.engine.core.presentation.window.project.rememberProjectWindowState
import com.davils.kide.engine.core.presentation.window.settings.rememberSettingsWindowState
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW_SIZE
import com.davils.kide.engine.core.presentation.window.start.rememberStartWindowState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class EngineWindowOptionsTest : FunSpec({
    context("the windows of Kide") {
        test("open in their size with the phoenix as their icon") {
            runComposeUiTest {
                setContent {
                    rememberProjectWindowState(isPopped = false).window.size shouldBe PROJECT_WINDOW_SIZE
                    rememberProjectWindowState(isPopped = true).window.size shouldBe SUB_WINDOW_SIZE
                    rememberStartWindowState().window.size shouldBe START_WINDOW_SIZE
                    rememberSettingsWindowState().window.size shouldBe SUB_WINDOW_SIZE
                    val least = DpSize(width = 1280.dp, height = 720.dp)
                    listOf(START_WINDOW_SIZE, SUB_WINDOW_SIZE).distinct() shouldBe listOf(least)
                    val _ = engineWindowOptions().icon.shouldNotBeNull()
                }
            }
        }
    }
})
