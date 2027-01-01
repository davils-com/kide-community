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

package com.davils.kide.engine.core.presentation.menubar

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.domain.model.product.ProductDetails
import com.davils.kide.engine.core.fixture.PrimaryKey
import com.davils.kide.engine.core.fixture.menubar.MenuBarMock
import com.davils.kide.engine.core.fixture.project.awaitCount
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHost
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.clipboard.TransferClipboard
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kiro.ui.transfer.picker.FilePicker
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private val DETAILS: ProductDetails = ProductDetails(
    name = "Kide Community",
    version = "1.2.3",
    java = "OpenJDK 26",
    system = "Linux 7 amd64",
)

private val Desk = destination<DeskRoute, NoController>(id = "desk", path = "desk") {
    decode { DeskRoute }
    title { _ -> "Desk" }
    content { _ -> }
}

private val DeskWindow: WindowKind<NoController> = windowKind(id = "desk") { start(Desk) }

@OptIn(ExperimentalTestApi::class)
private suspend fun commanded(
    source: MenuBarMock,
    isNative: Boolean = false,
    picker: FilePicker = FilePickerMock(),
    clipboard: TransferClipboard = TransferClipboardMock(),
    test: ComposeUiTest.(runner: ShortcutRunner) -> Unit,
) {
    scoped { scope ->
        val navigation = testNavigation(scope = scope, host = { install(Shortcuts) }) {
            windows(DeskWindow)
            destinations(Desk)
        }
        val window = navigation.awaitWindow(DeskWindow)
        val addons = navigation.host.addons
        val keymap = addons.find(Shortcuts).shouldNotBeNull()
        val commands = WindowCommands(details = DETAILS, isNative = isNative) { source }
        val found = mutableListOf<ShortcutRunner>()
        runComposeUiTest {
            setContent {
                ApplicationThemeProvider(theme = Theme.dark()) {
                    CompositionLocalProvider(
                        LocalFilePicker provides picker,
                        LocalTransferClipboard provides clipboard,
                    ) {
                        ShortcutHost(keymap) {
                            commands.Content(window)
                            rememberShortcutRunner()?.let(found::add)
                        }
                    }
                }
            }
            waitForIdle()
            test(found.last())
        }
        val _ = navigation.stop()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key, held: List<Key>) {
    onNode(isRoot()).performKeyInput {
        held.forEach(::keyDown)
        pressKey(key)
        held.reversed().forEach(::keyUp)
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class WindowCommandsTest : FunSpec({
    context("the commands of a window") {
        test("run with their keys wherever the user is") {
            val source = MenuBarMock()
            commanded(source) {
                press(Key.N, listOf(PrimaryKey, Key.ShiftLeft))
                press(Key.S, listOf(PrimaryKey, Key.AltLeft))
                press(Key.Q, listOf(PrimaryKey))
                source.calls.value shouldContainExactly listOf("create", "settings start", "quit")
            }
        }

        test("lead from the menu bar to a page, the projects and the end of one") {
            val source = MenuBarMock()
            commanded(source) { runner ->
                runner.canRun(EngineActions.CloseProject) shouldBe false
                source.shown.value = "nori"
                waitUntil { runner.canRun(EngineActions.CloseProject) }
                val actions = listOf(
                    EngineActions.CloseProject,
                    EngineActions.ShowProjects,
                    EngineActions.ShowPlugins,
                    EngineActions.ShowLog,
                )
                actions.forEach { action -> runner.run(action) shouldBe true }
                waitUntil { source.calls.value.size == actions.size }
                source.calls.value.take(2) shouldContainExactly listOf("close", "projects")
            }
        }

        test("rest until Kide is set up, except for quitting and what is about Kide") {
            val source = MenuBarMock(isReady = false)
            commanded(source) { runner ->
                press(Key.N, listOf(PrimaryKey, Key.ShiftLeft))
                press(Key.O, listOf(PrimaryKey))
                source.calls.value shouldBe emptyList()
                runner.canRun(EngineActions.ShowAbout) shouldBe true
                press(Key.Q, listOf(PrimaryKey))
                source.calls.value shouldContainExactly listOf("quit")
            }
        }

        test("leave quitting to the menu of the application on macOS") {
            val source = MenuBarMock()
            commanded(source, isNative = true) { runner -> runner.canRun(EngineActions.Quit) shouldBe false }
        }

        test("ask for a directory and lead to the projects where the system has no dialog") {
            val source = MenuBarMock()
            val picker = FilePickerMock(failure = FilePickerFailure.Unavailable)
            commanded(source, picker = picker) { runner ->
                runner.run(EngineActions.OpenProject) shouldBe true
                waitUntil { source.calls.value == listOf("type") }
                val [request] = picker.directoryRequests
                request.start shouldBe "/home/ada"
            }
        }

        test("open the directory the user chose") {
            val source = MenuBarMock()
            val directory = tempdir()
            val picker = FilePickerMock(directory = transferFile(directory.toPath()))
            commanded(source, picker = picker) { runner ->
                runner.run(EngineActions.OpenProject) shouldBe true
                waitUntil { source.calls.value == listOf("open $directory") }
            }
        }

        test("show what is about Kide in the window") {
            val clipboard = TransferClipboardMock()
            commanded(MenuBarMock(), clipboard = clipboard) { runner ->
                runner.run(EngineActions.ShowAbout) shouldBe true
                val facts = listOf("Kide Community", "Version 1.2.3", "Java: OpenJDK 26", "System: Linux 7 amd64")
                facts.forEach(::awaitText)
                onNode(hasContentDescription("Copy details") and hasClickAction()).performClick()
                waitUntil { clipboard.content?.text == DETAILS.summary }
                onNode(hasText("Close") and hasClickAction()).performClick()
                awaitCount(text = "Version 1.2.3", count = 0)
            }
        }
    }

    context("the details of Kide") {
        test("are one text to copy") {
            DETAILS.summary shouldBe "Kide Community 1.2.3\nOpenJDK 26\nLinux 7 amd64"
        }
    }
})
