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

package com.davils.kide.plugin.terminal.fixture

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.rightClick
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.settings.OptionsStore
import com.davils.kide.sdk.core.service.HostSystem
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

private const val PATIENCE: Long = 10_000

private val isMac: Boolean = HostSystem.current == HostSystem.MacOs

private val terminals: SemanticsMatcher =
    hasContentDescription("Terminal") and SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)

@OptIn(ExperimentalTestApi::class)
internal class ScreenBench(
    private val ui: ComposeUiTest,
    val starter: FakeStarter,
    val board: TerminalBoard,
    val store: OptionsStore,
    private val router: WindowRouter,
    val window: WindowHandle,
) {
    val clipboard: TransferClipboardMock = TransferClipboardMock()
    val links: OpenedLinks = OpenedLinks()
    val picker: FilePickerMock = FilePickerMock()
    val process: FakeProcess get() = starter.processes.last()

    fun await(check: () -> Boolean) {
        ui.waitUntil(timeoutMillis = PATIENCE, condition = check)
    }

    suspend fun aside(dispatcher: CoroutineDispatcher = Dispatchers.Default, block: suspend () -> Unit) {
        withContext(dispatcher) { block() }
    }

    fun awaitProcesses(count: Int) {
        await { starter.processes.size == count }
    }

    fun awaitText(text: String) {
        await { countOf(text) > 0 }
    }

    fun awaitNoText(text: String) {
        await { countOf(text) == 0 }
    }

    fun click(text: String) {
        awaitText(text)
        val named = ui.onAllNodes(hasText(text))
        named.onLast().performClick()
    }

    fun clickIcon(name: String) {
        val named = ui.onAllNodes(hasContentDescription(name))
        await { named.fetchSemanticsNodes().isNotEmpty() }
        named.onLast().performClick()
    }

    fun closeTab() {
        val tabs = ui.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        tabs.onLast().performMouseInput { click(position = center, button = MouseButton.Tertiary) }
    }

    fun clickTerminal() {
        first().performClick()
    }

    fun openMenu() {
        first().performMouseInput { rightClick(center) }
    }

    fun chord(key: Key, plain: Key = key, hasShift: Boolean = false) {
        val shift = Key.ShiftLeft.takeIf { hasShift }
        press(mac = listOfNotNull(Key.MetaLeft, shift, key), other = listOf(Key.CtrlLeft, Key.ShiftLeft, plain))
    }

    fun press(mac: List<Key>, other: List<Key> = mac) {
        val keys = mac.takeIf { isMac } ?: other
        first().performKeyInput {
            keys.forEach(::keyDown)
            keys.reversed().forEach(::keyUp)
        }
    }

    fun enter(text: String) {
        val fields = ui.onAllNodes(hasSetTextAction())
        await { fields.fetchSemanticsNodes().isNotEmpty() }
        fields.onLast().performTextReplacement(text)
    }

    fun strike(keys: List<Key>) {
        val fields = ui.onAllNodes(hasSetTextAction())
        fields.onLast().performKeyInput {
            keys.forEach(::keyDown)
            keys.reversed().forEach(::keyUp)
        }
    }

    suspend fun leaving(dispatcher: CoroutineDispatcher = Dispatchers.Default, block: () -> Unit) {
        coroutineScope {
            val closing = async(dispatcher) { router.close(window) }
            block()
            ui.waitUntil(timeoutMillis = PATIENCE, condition = closing::isCompleted)
        }
    }

    private fun first(): SemanticsNodeInteraction = ui.onAllNodes(terminals).onFirst()

    private fun countOf(text: String): Int = ui.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().size
}
