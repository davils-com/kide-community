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

package com.davils.kide.plugin.git

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.plugin.git.texts.GitTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.ui.components.docking.layout.DockEdge
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 5.seconds

@OptIn(ExperimentalTestApi::class)
class GitPluginTest : FunSpec({
    context("the plugin Git") {
        test("adds a tool window that lies at the right of a project and nowhere else") {
            testPlugin(GitPlugin()) {
                open(GitRoute) shouldBe true
                val [window] = navigation.windows
                val workspace = window.workspace.shouldNotBeNull()
                val [view] = workspace.state.value.views
                val tool = view.tool.shouldNotBeNull()
                tool.icon shouldBe IconKey("git-branch")
                tool.edges shouldBe setOf(DockEdge.End)
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil { onNodeWithText("Nothing to show yet").isDisplayed() }
                }
                unload() shouldBe true
            }
        }

        test("adds an entry to the menu of a project that opens the tool window") {
            testPlugin(GitPlugin()) {
                val [window] = navigation.awaitWindows(count = 1)
                val menu = navigation.router.menuOf(window = window, key = Menus.Main).shouldNotBeNull()
                val [entry] = withTimeout(PATIENCE) { menu.nodes.first { nodes -> nodes.isNotEmpty() } }
                val item = entry.shouldBeInstanceOf<MenuNode.Item>()
                item.label shouldBe GitTexts.title
                menu.select(item).isSuccess shouldBe true
                val workspace = window.workspace.shouldNotBeNull()
                withTimeout(PATIENCE) { workspace.state.first { state -> state.views.size == 1 } }
            }
        }
    }
})
