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

package com.davils.kide.plugin.terminal

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.ui.components.docking.layout.DockEdge
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class TerminalPluginTest : FunSpec({
    context("the plugin Terminal") {
        test("adds a tool window that lies at the bottom of a project and nowhere else") {
            testPlugin(TerminalPlugin()) {
                open(TerminalRoute) shouldBe true
                val [window] = navigation.windows
                val workspace = window.workspace.shouldNotBeNull()
                val [view] = workspace.state.value.views
                val tool = view.tool.shouldNotBeNull()
                tool.icon shouldBe IconKey("terminal")
                tool.edges shouldBe setOf(DockEdge.Bottom)
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil { onNodeWithText("No shell yet").isDisplayed() }
                }
                unload() shouldBe true
            }
        }
    }
})
