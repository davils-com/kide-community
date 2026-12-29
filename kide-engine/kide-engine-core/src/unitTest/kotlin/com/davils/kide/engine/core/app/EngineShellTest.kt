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

package com.davils.kide.engine.core.app

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.app.addon.settings.appearanceControllerOf
import com.davils.kide.engine.core.app.addon.settings.languageControllerOf
import com.davils.kide.engine.core.app.addon.settings.logControllerOf
import com.davils.kide.engine.core.app.addon.settings.pluginsControllerOf
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.main.Home
import com.davils.kide.engine.core.presentation.main.MainWindow
import com.davils.kide.engine.core.presentation.settings.SETTINGS_WINDOW_SIZE
import com.davils.kide.engine.core.presentation.settings.appearanceDestination
import com.davils.kide.engine.core.presentation.settings.languageDestination
import com.davils.kide.engine.core.presentation.settings.logDestination
import com.davils.kide.engine.core.presentation.settings.pluginsDestination
import com.davils.kide.engine.core.presentation.settings.rememberSettingsWindowState
import com.davils.kide.engine.core.presentation.settings.settingsMenu
import com.davils.kide.engine.core.presentation.settings.settingsWindow
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val LOG: String = "Log"

private val appearance = appearanceDestination { appearanceControllerOf(AppearanceRepository(AppearanceMock())) }

private val language = languageDestination {
    val record = LanguageRecord(chosen = null, languages = EngineLanguages.all)
    languageControllerOf(LanguageRepository(LanguageMock(record)))
}

private val plugins = pluginsDestination { pluginsControllerOf(PluginRepository(PluginMock())) }

private val log = logDestination {
    logControllerOf(LogRepository(LogMock(LogRecord(level = LogLevel.Info, file = null))))
}

@OptIn(ExperimentalTestApi::class)
class EngineShellTest : FunSpec({
    context("the shell of the engine") {
        test("leads through the pages of the settings in their window") {
            scoped { scope ->
                val kind = settingsWindow(start = appearance)
                val navigation = testNavigation(scope) {
                    windows(kind)
                    destinations(appearance, language, log, plugins)
                    menus(settingsMenu(appearance = appearance, language = language, log = log, plugins = plugins))
                }
                val window = navigation.awaitWindow(kind)
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(router = navigation.router, window = window, shell = EngineShell)
                        }
                    }
                    onNodeWithText("Font size").assertIsDisplayed()
                    onNode(hasText("Language") and hasClickAction()).performClick()
                    waitUntil { onAllNodes(hasText("Language of the application")).fetchSemanticsNodes().size == 1 }
                    onNode(hasText(LOG) and hasClickAction()).performClick()
                    waitUntil { onAllNodes(hasText("Level")).fetchSemanticsNodes().size == 1 }
                }
                val _ = navigation.stop()
            }
        }

        test("puts pages that belong together into a dropdown and says where the user is") {
            scoped { scope ->
                val kind = settingsWindow(start = appearance)
                val navigation = testNavigation(scope) {
                    windows(kind)
                    destinations(appearance, language, log, plugins)
                    menus(settingsMenu(appearance = appearance, language = language, log = log, plugins = plugins))
                }
                val window = navigation.awaitWindow(kind)
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(router = navigation.router, window = window, shell = EngineShell)
                        }
                    }
                    onAllNodes(hasText("Interface")).fetchSemanticsNodes().size shouldBe 2
                    onAllNodes(hasText("Plugins")).fetchSemanticsNodes().size shouldBe 0
                    onNode(hasText("Installed plugins") and hasClickAction()).assertIsDisplayed()
                }
                val _ = navigation.stop()
            }
        }

        test("leaves the space to the page where the window is narrow or everything is large") {
            scoped { scope ->
                val kind = settingsWindow(start = appearance)
                val navigation = testNavigation(scope) {
                    windows(kind)
                    destinations(appearance, language, log, plugins)
                    menus(settingsMenu(appearance = appearance, language = language, log = log, plugins = plugins))
                }
                val window = navigation.awaitWindow(kind)
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(
                                router = navigation.router,
                                window = window,
                                shell = EngineShell,
                                modifier = Modifier.width(450.dp),
                            )
                        }
                    }
                    val page = onNodeWithText("Font size").getUnclippedBoundsInRoot()
                    page.left shouldBeLessThan 120.dp
                }
                val _ = navigation.stop()
            }
        }

        test("shows the main window without a menu") {
            scoped { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home)
                }
                val window = navigation.awaitWindow(MainWindow)
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(router = navigation.router, window = window, shell = EngineShell)
                        }
                    }
                    onNodeWithText(LOG).assertDoesNotExist()
                }
                val _ = navigation.stop()
            }
        }
    }

    context("the window of the settings") {
        test("opens in its size") {
            runComposeUiTest {
                setContent { rememberSettingsWindowState().window.size shouldBe SETTINGS_WINDOW_SIZE }
            }
        }
    }
})
