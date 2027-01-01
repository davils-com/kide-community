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

package com.davils.kide.plugin.mail.fixture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kiro.ui.transfer.testing.FilePickerMock

private const val PATIENCE: Long = 10_000
internal const val WIDE: Int = 1_600
private const val HEIGHT: Int = 2_400

@OptIn(ExperimentalTestApi::class)
internal suspend fun showing(
    page: @Composable () -> Unit,
    picker: FilePickerMock = FilePickerMock(),
    browser: UriHandler = OpenedAddresses(),
    width: Int = WIDE,
    test: suspend ComposeUiTest.() -> Unit,
) {
    runDesktopComposeUiTest(width = width, height = HEIGHT) {
        setContent {
            CompositionLocalProvider(LocalFilePicker provides picker, LocalUriHandler provides browser) {
                ApplicationThemeProvider(theme = Theme.light()) {
                    page()
                }
            }
        }
        test()
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.isShown(text: String): Boolean {
    val nodes = onAllNodesWithText(text).fetchSemanticsNodes()
    return nodes.isNotEmpty()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.await(text: String) {
    waitUntil(timeoutMillis = PATIENCE) { isShown(text) }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.press(text: String) {
    await(text)
    val first = onAllNodesWithText(text).onFirst()
    val _ = first.performClick()
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pressIcon(name: String) {
    val icons = onAllNodesWithContentDescription(name)
    waitUntil(timeoutMillis = PATIENCE) { icons.fetchSemanticsNodes().isNotEmpty() }
    val _ = icons.onFirst().performClick()
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.askMenu(text: String) {
    await(text)
    val first = onAllNodesWithText(text).onFirst()
    val _ = first.performMouseInput { rightClick() }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.type(key: Key, held: List<Key> = emptyList()) {
    val root = onAllNodes(isRoot()).onFirst()
    val _ = root.performKeyInput {
        held.forEach { one -> keyDown(one) }
        pressKey(key)
        held.forEach { one -> keyUp(one) }
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.entry(index: Int): SemanticsNodeInteraction = onAllNodes(hasSetTextAction())[index]
