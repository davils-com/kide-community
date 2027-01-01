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

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.plugin.terminal.TerminalPlugin
import com.davils.kide.plugin.terminal.TerminalRoute
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.picker.LocalFilePicker

@OptIn(ExperimentalTestApi::class)
internal suspend fun withScreen(settings: String? = null, block: suspend ScreenBench.() -> Unit) {
    val starter = FakeStarter()
    testPlugin(TerminalPlugin(hostOf(starter)), settings = settings) {
        val project = openProject("Nori")
        check(open(TerminalRoute)) { "The tool window does not open" }
        val own = services.of(project)
        runComposeUiTest {
            val bench = ScreenBench(
                ui = this,
                starter = starter,
                board = own.service(),
                store = own.service(),
                router = navigation.router.windows,
                window = navigation.windows.single(),
            )
            setContent {
                CompositionLocalProvider(
                    LocalTransferClipboard provides bench.clipboard,
                    LocalUriHandler provides bench.links,
                    LocalFilePicker provides bench.picker,
                ) {
                    Window()
                }
            }
            bench.awaitProcesses(1)
            bench.block()
        }
    }
}
