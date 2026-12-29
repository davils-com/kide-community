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

package com.davils.kide.engine.core.presentation.main

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.app.addon.settings.pluginsControllerOf
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.fixture.plugin.NoteRoute
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.settings.controller.plugin.PluginsController
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec

private val note = destination<NoteRoute, PluginsController>(id = "note", path = "note") {
    decode { NoteRoute }
    title { _ -> "Note" }
    controller { _ -> pluginsControllerOf(PluginRepository(PluginMock())) }
    content { _ -> BasicText("the page of the note") }
}

@OptIn(ExperimentalTestApi::class)
class MainShellTest : FunSpec({
    context("the main window") {
        test("shows a menu as soon as a plugin adds a page") {
            scoped { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, note)
                    menu(Menus.Main) { item(destination = note, icon = IconKey("activity")) }
                }
                val window = navigation.awaitWindow(MainWindow)
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(router = navigation.router, window = window, shell = MainShell)
                        }
                    }
                    onNode(hasText("Note") and hasClickAction()).performClick()
                    waitUntil { onAllNodes(hasText("the page of the note")).fetchSemanticsNodes().size == 1 }
                }
                val _ = navigation.stop()
            }
        }
    }
})
