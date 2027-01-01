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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTransferAction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.UnsignedRecord
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.fixture.Dragged
import com.davils.kide.engine.core.fixture.PingCandidate
import com.davils.kide.engine.core.fixture.PingRecord
import com.davils.kide.engine.core.fixture.controller.pluginsControllerOf
import com.davils.kide.engine.core.fixture.started
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kiro.ui.transfer.picker.FilePicker
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import java.io.File

private const val QUESTION: String = "Allow unsigned plugins?"
private const val DROP: String = "Drop a plugin from this computer here, or click to choose a file."
private const val INSTALL: String = "Install Ping 1.1.0?"
private const val TRUST: String = "Trust and install"
private const val SHORT: Int = 2
private const val PATIENCE: Long = 10_000L
private val NARROW: Dp = 400.dp
private const val NONE: String = "No plugin is installed."

private fun archiveIn(root: File, name: String = "ping.jar"): File {
    val archive = root.resolve(name)
    archive.writeText("archive")
    return archive
}

@OptIn(ExperimentalTestApi::class)
private suspend fun showing(
    source: PluginMock,
    picker: FilePicker = FilePickerMock(),
    width: Dp = Dp.Unspecified,
    test: suspend ComposeUiTest.() -> Unit,
) {
    val controller = pluginsControllerOf(PluginRepository(source))
    started(controller) {
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalFilePicker provides picker) {
                    ApplicationThemeProvider(theme = Theme.dark()) {
                        Box(Modifier.width(width)) { PluginsPage(controller) }
                    }
                }
            }
            test()
        }
    }
}

@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
private fun ComposeUiTest.drop(file: File): Boolean {
    val area = onNodeWithText(DROP, useUnmergedTree = true).fetchSemanticsNode()
    val event = DragAndDropEvent(
        action = DragAndDropTransferAction.Copy,
        nativeEvent = Dragged(listOf(file)),
        positionInRootImpl = area.boundsInRoot.center,
    )
    val root = (this as SkikoComposeUiTest).scene.rootDragAndDropNode
    val isAccepted = root.acceptDragAndDropTransfer(event)
    root.onStarted(event)
    root.onEntered(event)
    root.onMoved(event)
    val isTaken = root.onDrop(event)
    root.onEnded(event)
    return isAccepted && isTaken
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.awaitText(text: String) {
    waitUntil(timeoutMillis = PATIENCE) {
        val shown = onAllNodes(hasText(text, substring = true))
        shown.fetchSemanticsNodes().isNotEmpty()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.awaitGone(text: String) {
    waitUntil(timeoutMillis = PATIENCE) {
        val shown = onAllNodes(hasText(text))
        shown.fetchSemanticsNodes().isEmpty()
    }
}

@OptIn(ExperimentalTestApi::class)
class PluginsPageTest : FunSpec({
    context("the page of the plugins") {
        test("shows what is installed, with the icon the plugin brings") {
            showing(PluginMock(plugins = listOf(PingRecord))) {
                onNodeWithText("Ping").assertIsDisplayed()
                onNodeWithText("Version 1.0.0, ACME").assertIsDisplayed()
                val image = onRoot().captureToImage()
                val pixels = image.toPixelMap()
                val isDrawn = (0 until pixels.width).any { x ->
                    (0 until pixels.height).any { y -> pixels[x, y] == Color.Red }
                }
                isDrawn shouldBe true
            }
        }

        test("says when nothing is installed, and warns of the switches of the start") {
            showing(PluginMock(isSafeMode = true, allowance = UnsignedRecord(isRequested = true))) {
                onNodeWithText(NONE).assertIsDisplayed()
                onNodeWithText("Kide was started in safe mode.", substring = true).assertIsDisplayed()
                onNodeWithText("Kide accepts unsigned plugins", substring = true).assertIsDisplayed()
            }
        }

        test("tells what is wrong with a plugin, for every reason there is") {
            val faults = FaultKind.entries.map { kind ->
                PingRecord.copy(id = "com.acme.$kind", publisher = null, icon = null, fault = PluginFault(kind))
            }
            showing(PluginMock(plugins = faults + PingRecord.copy(isRunning = false, isRetained = true))) {
                val shown = onAllNodes(hasText("Not running")).fetchSemanticsNodes()
                shown.size shouldBe FaultKind.entries.size - 1
                onNodeWithText("A window failed", substring = true).assertExists()
                onNodeWithText("The plugin was changed after it was signed or installed.").assertExists()
                onNodeWithText("Not started").assertExists()
                onNodeWithText("Restart Kide", substring = true).assertExists()
            }
        }

        test("tells the whole reason in a narrow window") {
            val crashed = PingRecord.copy(fault = PluginFault(FaultKind.Crashed))
            showing(source = PluginMock(plugins = listOf(crashed)), width = NARROW) {
                val reason = onNodeWithText("A window failed", substring = true)
                val layouts = mutableListOf<TextLayoutResult>()
                reason.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> read(layouts) }
                val layout = layouts.single()
                layout.lineCount shouldBeGreaterThan SHORT
                layout.didOverflowHeight shouldBe false
            }
        }
    }

    context("installing") {
        test("starts with a file that is dropped on the page") {
            val archive = archiveIn(tempdir())
            showing(PluginMock(candidate = Outcome.Success(PingCandidate))) {
                drop(archive) shouldBe true
                awaitText(INSTALL)
                onNodeWithText("Tells whether an address answers.").assertExists()
                onNodeWithText("SHA-256 A1B2 C3D4").assertExists()
                onNodeWithText("Reads and writes files of Kide").assertExists()
                onNodeWithText("Kide does not know this publisher yet.", substring = true).assertExists()
                onNodeWithText(TRUST).performClick()
                awaitText("Version 1.1.0")
            }
        }

        test("starts with a file from the dialog, and stops where the user cancels") {
            val archive = archiveIn(tempdir())
            val known = PingCandidate.copy(
                description = null,
                capabilities = listOf("com.acme.power"),
                installedVersion = "1.0.0",
                isTrusted = true,
            )
            val picker = FilePickerMock(files = listOf(transferFile(archive.toPath())))
            showing(source = PluginMock(candidate = Outcome.Success(known)), picker = picker) {
                onNodeWithText(DROP, useUnmergedTree = true).performClick()
                awaitText("Replace Ping 1.0.0 with 1.1.0?")
                onNodeWithText("com.acme.power").assertExists()
                onNodeWithText("Install").assertExists()
                onNodeWithText("Cancel").performClick()
                awaitText(NONE)
                picker.requests.single().extensions shouldBe setOf("jar")
            }
        }

        test("does not take a file that is no archive") {
            val text = archiveIn(tempdir(), name = "ping.txt")
            showing(PluginMock(candidate = Outcome.Success(PingCandidate))) {
                drop(text) shouldBe false
                onNodeWithText(INSTALL).assertDoesNotExist()
            }
        }

        test("warns where nobody signed the plugin or somebody else did") {
            val archive = archiveIn(tempdir())
            val candidates = mapOf(
                PingCandidate.copy(publisher = null, isTrusted = true) to "This plugin has no signature.",
                PingCandidate.copy(isOtherPublisher = true) to "was signed with another certificate.",
            )
            candidates.forEach { (candidate, warning) ->
                showing(PluginMock(candidate = Outcome.Success(candidate))) {
                    drop(archive) shouldBe true
                    awaitText(warning)
                }
            }
        }

        test("tells why a file was refused") {
            val archive = archiveIn(tempdir())
            showing(PluginMock()) {
                drop(archive) shouldBe true
                awaitText("The file is not a plugin for Kide.")
            }
        }
    }

    context("the switch for unsigned plugins") {
        test("asks before it is turned on, but not before it is turned off") {
            val source = PluginMock()
            showing(source) {
                onNode(isToggleable()).performClick()
                awaitText(QUESTION)
                onNodeWithText("Cancel").performClick()
                awaitGone(QUESTION)
                source.unsigned.current().isAllowed shouldBe false
                onNode(isToggleable()).performClick()
                awaitText(QUESTION)
                onNodeWithText("Allow").performClick()
                waitUntil(timeoutMillis = PATIENCE) { source.unsigned.current().isAllowed }
                onNode(isToggleable()).performClick()
                waitUntil(timeoutMillis = PATIENCE) { !source.unsigned.current().isAllowed }
            }
        }

        test("is locked where the administrator forbids them") {
            showing(PluginMock(allowance = UnsignedRecord(isChosen = true, isForbidden = true))) {
                val switch = onNode(isToggleable())
                switch.assertIsOff()
                switch.assertIsNotEnabled()
            }
        }
    }

    context("an installed plugin") {
        test("is switched off with its switch") {
            val source = PluginMock(plugins = listOf(PingRecord))
            showing(source) {
                onNodeWithContentDescription("Use Ping").performClick()
                waitUntil(timeoutMillis = PATIENCE) { source.records.current().none { plugin -> plugin.isEnabled } }
            }
        }

        test("is removed with or without its data") {
            listOf("Remove everything", "Keep data").forEach { choice ->
                showing(PluginMock(plugins = listOf(PingRecord))) {
                    onNodeWithContentDescription("Remove Ping").performClick()
                    awaitText("Remove Ping?")
                    onNodeWithText(choice).performClick()
                    awaitText(NONE)
                }
            }
        }
    }
})
