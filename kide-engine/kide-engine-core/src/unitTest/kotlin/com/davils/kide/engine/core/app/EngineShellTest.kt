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

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.HeadingMock
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.mock.ThemeMock
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.DraftRepository
import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.service.draft.AppearanceDraftService
import com.davils.kide.engine.core.data.service.draft.DraftService
import com.davils.kide.engine.core.domain.usecase.draft.DiscardDraft
import com.davils.kide.engine.core.domain.usecase.draft.WatchDraft
import com.davils.kide.engine.core.fixture.EnglishHeadings
import com.davils.kide.engine.core.fixture.PrimaryKey
import com.davils.kide.engine.core.fixture.controller.appearanceControllerOf
import com.davils.kide.engine.core.fixture.controller.languageControllerOf
import com.davils.kide.engine.core.fixture.controller.logControllerOf
import com.davils.kide.engine.core.fixture.controller.pluginsControllerOf
import com.davils.kide.engine.core.fixture.controller.themesControllerOf
import com.davils.kide.engine.core.fixture.controller.windowControllerOf
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.window.settings.SettingsWindowController
import com.davils.kide.engine.core.presentation.window.settings.appearanceDestination
import com.davils.kide.engine.core.presentation.window.settings.composable.DiscardDialog
import com.davils.kide.engine.core.presentation.window.settings.guardDraft
import com.davils.kide.engine.core.presentation.window.settings.languageDestination
import com.davils.kide.engine.core.presentation.window.settings.logDestination
import com.davils.kide.engine.core.presentation.window.settings.pluginsDestination
import com.davils.kide.engine.core.presentation.window.settings.settingsMenu
import com.davils.kide.engine.core.presentation.window.settings.settingsWindow
import com.davils.kide.engine.core.presentation.window.settings.themesDestination
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHost
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val LOG: String = "Log"
private const val APPEARANCE: String = "Appearance"
private const val THEMES: String = "Themes"
private const val LEVEL: String = "Level"
private const val INTERFACE: String = "Interface"
private const val SEARCH: String = "Search settings"
private const val SCALE: String = "Interface scale"
private const val FONT: String = "Font size"
private const val DARK: String = "Dark"
private const val RESTORE: String = "Restore defaults"
private const val APPLY: String = "Apply"
private const val QUESTION: String = "Discard changes?"
private const val REFUSED: String = "The setting could not be saved"
private const val LANGUAGE: String = "Language of the application"

private val SHORT: Dp = 420.dp

private val field: SemanticsMatcher = hasSetTextAction() and hasContentDescription(SEARCH)

private val appearance = appearanceDestination { appearanceControllerOf(AppearanceRepository(AppearanceMock())) }

private val language = languageDestination {
    val record = LanguageRecord(chosen = null, languages = EngineLanguages.all)
    languageControllerOf(LanguageRepository(LanguageMock(record)))
}

private val plugins = pluginsDestination { pluginsControllerOf(PluginRepository(PluginMock())) }

private val themes = themesDestination {
    themesControllerOf(ThemeRepository(ThemeMock()), AppearanceRepository(AppearanceMock()))
}

private val log = logDestination {
    logControllerOf(LogRepository(LogMock(LogRecord(level = LogLevel.Info, file = null))))
}

private fun windowController(draft: DraftService = DraftService()): SettingsWindowController = windowControllerOf(
    headings = HeadingRepository(HeadingMock(EnglishHeadings)),
    draft = DraftRepository(draft),
)

private fun menuOf(appearance: Destination<*, *>): Menu =
    settingsMenu(appearance = appearance, themes = themes, language = language, log = log, plugins = plugins)

private fun draftedAppearance(source: AppearanceMock, draft: DraftService) = appearanceDestination { context ->
    val drafts = DraftRepository(draft)
    context.guardDraft(watchDraft = WatchDraft(drafts), discardDraft = DiscardDraft(drafts))
    appearanceControllerOf(AppearanceRepository(AppearanceDraftService(source = source, draft = draft)))
}

@OptIn(ExperimentalTestApi::class)
private suspend fun showingSettings(
    modifier: Modifier = Modifier,
    source: AppearanceMock = AppearanceMock(),
    test: ComposeUiTest.() -> Unit,
) {
    scoped { scope ->
        val draft = DraftService()
        val appearance = draftedAppearance(source = source, draft = draft)
        val kind = settingsWindow(start = appearance) { windowController(draft) }
        val navigation = testNavigation(scope = scope, host = { install(Shortcuts) }) {
            windows(kind)
            destinations(appearance, themes, language, log, plugins)
            menus(menuOf(appearance))
        }
        val window = navigation.awaitWindow(kind)
        val addons = navigation.host.addons
        val keymap = addons.find(Shortcuts).shouldNotBeNull()
        runComposeUiTest {
            setContent {
                ApplicationThemeProvider(theme = Theme.dark()) {
                    ShortcutHost(keymap) {
                        WindowContent(
                            router = navigation.router,
                            window = window,
                            shell = EngineShell(),
                            modifier = modifier,
                            leaveDialog = { request, confirmation ->
                                DiscardDialog(request = request, confirmation = confirmation)
                            },
                        )
                    }
                }
            }
            waitForIdle()
            test()
        }
        val _ = navigation.stop()
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.nodesOf(matcher: SemanticsMatcher): List<SemanticsNode> {
    val found = onAllNodes(matcher)
    return found.fetchSemanticsNodes()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOf(text: String): Int = nodesOf(hasText(text)).size

@OptIn(ExperimentalTestApi::class)
class EngineShellTest : FunSpec({
    context("the shell of the engine") {
        test("leads through the pages of the settings in their window") {
            scoped { scope ->
                val kind = settingsWindow(start = appearance) { windowController() }
                val navigation = testNavigation(scope) {
                    windows(kind)
                    destinations(appearance, themes, language, log, plugins)
                    menus(menuOf(appearance))
                }
                val window = navigation.awaitWindow(kind)
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(router = navigation.router, window = window, shell = EngineShell())
                        }
                    }
                    onNodeWithText(FONT).assertIsDisplayed()
                    onNode(hasText("Language") and hasClickAction()).performClick()
                    waitUntil { onAllNodes(hasText(LANGUAGE)).fetchSemanticsNodes().size == 1 }
                    onNode(hasText(LOG) and hasClickAction()).performClick()
                    waitUntil { onAllNodes(hasText(LEVEL)).fetchSemanticsNodes().size == 1 }
                }
                val _ = navigation.stop()
            }
        }

        test("leaves the space to the page where the window is narrow or everything is large") {
            scoped { scope ->
                val kind = settingsWindow(start = appearance) { windowController() }
                val navigation = testNavigation(scope) {
                    windows(kind)
                    destinations(appearance, themes, language, log, plugins)
                    menus(menuOf(appearance))
                }
                val window = navigation.awaitWindow(kind)
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(
                                router = navigation.router,
                                window = window,
                                shell = EngineShell(),
                                modifier = Modifier.width(450.dp),
                            )
                        }
                    }
                    val page = onNodeWithText(FONT).getUnclippedBoundsInRoot()
                    page.left shouldBeLessThan 120.dp
                }
                val _ = navigation.stop()
            }
        }

        test("puts pages that belong together into a dropdown and says where the user is") {
            showingSettings {
                countOf(INTERFACE) shouldBe 2
                countOf("Plugins") shouldBe 0
                onNode(hasText("Installed plugins") and hasClickAction()).assertIsDisplayed()
                onNode(hasText(LOG) and hasClickAction()).performClick()
                waitUntil { countOf(LEVEL) == 1 }
                countOf("Settings") shouldBe 1
                countOf(INTERFACE) shouldBe 1
            }
        }

        test("keeps the appearance and the themes together in a dropdown of their own") {
            showingSettings {
                countOf(THEMES) shouldBe 1
                val groups = onAllNodes(hasText(APPEARANCE) and hasClickAction())
                groups.onFirst().performClick()
                waitUntil { countOf(THEMES) == 0 }
                onNode(hasText("Language") and hasClickAction()).assertIsDisplayed()
                groups.onFirst().performClick()
                waitUntil { countOf(THEMES) == 1 }
                onNode(hasText(THEMES) and hasClickAction()).performClick()
                waitUntil { countOf("New theme") == 1 }
            }
        }

        test("leaves only what matches while the user types, and shows everything again afterwards") {
            showingSettings {
                onNodeWithContentDescription(SEARCH).performTextInput("scale")
                waitUntil { countOf(SCALE) == 2 }
                countOf(FONT) shouldBe 0
                onNode(isFocused()).performTextReplacement("level")
                waitUntil { countOf(LEVEL) == 2 }
                countOf("Days to keep") shouldBe 0
                onNode(isFocused()).performKeyInput { pressKey(Key.Escape) }
                waitUntil { countOf(INTERFACE) == 1 }
                countOf(LEVEL) shouldBe 1
            }
        }

        test("goes to the chosen setting with the keyboard") {
            showingSettings {
                onNode(isRoot()).performKeyInput { withKeyDown(PrimaryKey) { pressKey(Key.F) } }
                waitForIdle()
                onNode(isFocused()).performTextInput("language of")
                waitUntil { countOf(LANGUAGE) == 2 }
                onNodeWithContentDescription(SEARCH).assertIsFocused()
                onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
                waitUntil { nodesOf(field and isFocused()).isEmpty() }
                countOf(LANGUAGE) shouldBe 2
                onNode(isFocused()).assertExists()
            }
        }

        test("says when no setting is found") {
            showingSettings {
                onNodeWithContentDescription(SEARCH).performTextInput("xyz")
                waitUntil { countOf("No setting found") == 1 }
            }
        }

        test("opens the search from a narrow window") {
            showingSettings(Modifier.width(450.dp)) {
                nodesOf(field) shouldBe emptyList()
                onNodeWithContentDescription(SEARCH).performClick()
                waitUntil { nodesOf(field and isFocused()).size == 1 }
            }
        }

        test("applies a change only when the user says so") {
            val source = AppearanceMock()
            showingSettings(source = source) {
                countOf(APPLY) shouldBe 0
                onNodeWithText(DARK).performClick()
                waitUntil { countOf(APPLY) == 1 }
                source.records.current().mode shouldBe ColorMode.System
                onNodeWithText(APPLY).performClick()
                waitUntil { countOf(APPLY) == 0 }
                source.records.current().mode shouldBe ColorMode.Dark
            }
        }

        test("sees no change when the old value is chosen again or the change is reset") {
            val source = AppearanceMock()
            showingSettings(source = source) {
                onNodeWithText(DARK).performClick()
                waitUntil { countOf(APPLY) == 1 }
                onNodeWithText("System").performClick()
                waitUntil { countOf(APPLY) == 0 }
                onNodeWithText(DARK).performClick()
                waitUntil { countOf(APPLY) == 1 }
                onNodeWithText("Reset").performClick()
                waitUntil { countOf(APPLY) == 0 }
                source.records.current().mode shouldBe ColorMode.System
            }
        }

        test("shows the bar above the page, which scrolls clear of it") {
            showingSettings(Modifier.height(SHORT)) {
                onNodeWithText(DARK).performClick()
                waitUntil { countOf(APPLY) == 1 }
                waitForIdle()
                onNodeWithText(RESTORE).requestFocus()
                waitForIdle()
                val apply = onNodeWithText(APPLY).getUnclippedBoundsInRoot()
                val restore = onNodeWithText(RESTORE).getUnclippedBoundsInRoot()
                apply.bottom shouldBeLessThan SHORT
                restore.bottom shouldBeLessThan apply.top
            }
        }

        test("says that a change was refused and keeps it") {
            showingSettings(source = AppearanceMock(isWritable = false)) {
                onNodeWithText(DARK).performClick()
                waitUntil { countOf(APPLY) == 1 }
                onNodeWithText(APPLY).performClick()
                waitUntil { countOf(REFUSED) == 1 }
                countOf(APPLY) shouldBe 1
            }
        }

        test("asks before a page with changes is left") {
            val source = AppearanceMock()
            showingSettings(source = source) {
                onNodeWithText(DARK).performClick()
                waitUntil { countOf(APPLY) == 1 }
                onNode(hasText(LOG) and hasClickAction()).performClick()
                waitUntil { countOf(QUESTION) == 1 }
                onNodeWithText("Keep editing").performClick()
                waitUntil { countOf(QUESTION) == 0 }
                countOf(FONT) shouldBe 1
                countOf(APPLY) shouldBe 1
                onNode(hasText(LOG) and hasClickAction()).performClick()
                waitUntil { countOf(QUESTION) == 1 }
                onNodeWithText("Discard").performClick()
                waitUntil { countOf(LEVEL) == 1 && countOf(APPLY) == 0 }
                source.records.current().mode shouldBe ColorMode.System
            }
        }

        test("stays on a page with changes while the user searches") {
            showingSettings {
                onNodeWithText(DARK).performClick()
                waitUntil { countOf(APPLY) == 1 }
                onNodeWithContentDescription(SEARCH).performTextInput("level")
                waitUntil { countOf(LEVEL) == 1 }
                waitForIdle()
                countOf(QUESTION) shouldBe 0
                onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
                waitUntil { countOf(QUESTION) == 1 }
            }
        }
    }
})
