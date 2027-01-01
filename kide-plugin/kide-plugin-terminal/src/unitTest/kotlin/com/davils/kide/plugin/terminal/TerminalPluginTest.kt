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

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.fixture.FakeProcess
import com.davils.kide.plugin.terminal.fixture.FakeStarter
import com.davils.kide.plugin.terminal.fixture.ZSH
import com.davils.kide.plugin.terminal.fixture.hostOf
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockSide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith

private const val PATIENCE: Long = 10_000

private const val LAST: Int = 3

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOf(matcher: SemanticsMatcher): Int = onAllNodes(matcher).fetchSemanticsNodes().size

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.awaitNode(matcher: SemanticsMatcher) {
    waitUntil(timeoutMillis = PATIENCE) { countOf(matcher) > 0 }
}

@OptIn(ExperimentalTestApi::class)
class TerminalPluginTest : FunSpec({
    context("the plugin Terminal") {
        test("adds a tool window that lies at the bottom of a project and nowhere else") {
            testPlugin(TerminalPlugin(hostOf(FakeStarter()))) {
                open(TerminalRoute) shouldBe true
                val [window] = navigation.windows
                val workspace = window.workspace.shouldNotBeNull()
                val [view] = workspace.state.value.views
                val tool = view.tool.shouldNotBeNull()
                tool.icon shouldBe IconKey("terminal")
                tool.edges shouldBe setOf(DockEdge.Bottom)
                runComposeUiTest {
                    setContent { Window() }
                    awaitNode(hasText("No terminal open"))
                }
                unload() shouldBe true
            }
        }

        test("loses no settings and no terminals an earlier version of it wrote") {
            testPlugin(TerminalPlugin(hostOf(FakeStarter()))) { configurations.verify() }
        }

        test("opens the shell of the user in the folder of the project and shows what it says") {
            val starter = FakeStarter()
            testPlugin(TerminalPlugin(hostOf(starter))) {
                val project = openProject("Nori")
                open(TerminalRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil(timeoutMillis = PATIENCE) { starter.processes.isNotEmpty() }
                    val [process] = starter.processes
                    process.command.program shouldBe ZSH
                    process.command.folder shouldEndWith project.root.scheme.value
                    process.say("hello from zsh")
                    awaitNode(hasText("hello from zsh", substring = true))
                }
                unload() shouldBe true
                starter.processes.all(FakeProcess::isStopped) shouldBe true
            }
        }

        test("shows terminals beside each other, one alone and another by its button") {
            val starter = FakeStarter()
            testPlugin(TerminalPlugin(hostOf(starter))) {
                val project = openProject("Nori")
                open(TerminalRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil(timeoutMillis = PATIENCE) { starter.processes.size == 1 }
                    val board = services.of(project).service<TerminalBoard>()
                    board.open(side = DockSide.End).shouldNotBeNull()
                    waitUntil(timeoutMillis = PATIENCE) { starter.processes.size == 2 }
                    starter.processes.forEachIndexed { index, process -> process.say("pane $index") }
                    awaitNode(hasText("pane 0", substring = true))
                    awaitNode(hasText("pane 1", substring = true))
                    board.zoom()
                    waitUntil(timeoutMillis = PATIENCE) { countOf(hasText("pane 0", substring = true)) == 0 }
                    awaitNode(hasText("pane 1", substring = true))
                    board.zoom()
                    awaitNode(hasContentDescription("New terminal"))
                    onNodeWithContentDescription("New terminal").performClick()
                    waitUntil(timeoutMillis = PATIENCE) { starter.processes.size == LAST }
                    val layout = board.state.value.layout
                    layout.groups.size shouldBe 2
                }
                unload() shouldBe true
            }
        }
    }
})
