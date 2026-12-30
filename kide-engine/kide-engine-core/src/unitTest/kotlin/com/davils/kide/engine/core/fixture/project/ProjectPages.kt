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

package com.davils.kide.engine.core.fixture.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.data.dto.project.RecentProjectRecord
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import kotlin.time.Clock
import kotlin.time.Instant

private const val PATIENCE: Long = 10_000L

internal fun recentProject(name: String, opened: Instant = Clock.System.now()): RecentProjectRecord =
    RecentProjectRecord(path = "/home/ada/$name", name = name, opened = opened)

@OptIn(ExperimentalTestApi::class)
internal fun showing(
    picker: FilePickerMock = FilePickerMock(),
    theme: Theme = Theme.dark(),
    page: @Composable () -> Unit,
    test: ComposeUiTest.() -> Unit,
) {
    runComposeUiTest {
        setContent {
            ApplicationThemeProvider(theme = theme) {
                CompositionLocalProvider(LocalFilePicker provides picker) { page() }
            }
        }
        test()
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.countOf(text: String): Int {
    val found = onAllNodes(hasText(text))
    return found.fetchSemanticsNodes().size
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.awaitText(text: String) {
    waitUntil(timeoutMillis = PATIENCE) { countOf(text) >= 1 }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.awaitCount(text: String, count: Int) {
    waitUntil(timeoutMillis = PATIENCE) { countOf(text) == count }
}
