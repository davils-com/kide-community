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

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.ThemeMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.fixture.Night
import com.davils.kide.engine.core.fixture.NightRecord
import com.davils.kide.engine.core.fixture.TextFile
import com.davils.kide.engine.core.fixture.controller.themesControllerOf
import com.davils.kide.engine.core.fixture.started
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val CREATE: String = "New theme"

private const val EXPORT: String = "Export Night"

private const val EDIT: String = "Edit Night"

private const val NAME: String = "Night"

private const val RENAMED: String = "Late night"

private const val TERMINAL: String = "Terminal"

private const val COPIED: String = "my-dark-theme"

private const val ACCENT: String = "Hex value of Accent"

private const val BASE: String = "Base colors"

private const val RED: String = "#ff0000"

private const val WEAK: String = "Hard to read on"

private const val TRANSLUCENT: String = "#ff80402b"

private const val FAILED: String = "That did not work"

private val Red: Color = Color(0xFFFF0000)

private val Translucent: Color = Color(0x2BFF8040)

private val PLAIN: AppearanceRecord = AppearanceRecord(textScale = 1f, interfaceScale = 1f)

private fun ThemeMock.schemeOf(id: String): ColorScheme? {
    val themes = records.current()
    return themes.find { theme -> theme.id == id }?.scheme
}

private fun ThemeMock.baseOf(id: String): Map<BaseColor, Color> = schemeOf(id)?.base.orEmpty()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(label: String) {
    val button = onNodeWithContentDescription(label)
    button.performScrollTo().performClick()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.open(section: String) {
    val title = onNodeWithText(section)
    title.performScrollTo().performClick()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOf(text: String): Int {
    val found = onAllNodesWithText(text)
    return found.fetchSemanticsNodes().size
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.fill(label: String, text: String) {
    val field = onNodeWithContentDescription(label)
    field.performScrollTo().performTextReplacement(text)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.isShown(text: String): Boolean {
    val found = onAllNodesWithText(text = text, substring = true)
    return found.fetchSemanticsNodes().isNotEmpty()
}

@OptIn(ExperimentalTestApi::class)
private suspend fun shown(
    themes: ThemeMock = ThemeMock(records = listOf(NightRecord)),
    appearance: AppearanceMock = AppearanceMock(PLAIN),
    picker: FilePickerMock = FilePickerMock(),
    block: suspend ComposeUiTest.() -> Unit,
) {
    val controller = themesControllerOf(ThemeRepository(themes), AppearanceRepository(appearance))
    started(controller) {
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalFilePicker provides picker) {
                    ApplicationThemeProvider(theme = Theme.dark()) { ThemesPage(controller) }
                }
            }
            block()
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class ThemesPageTest : FunSpec({
    context("the page of the themes") {
        test("chooses a theme for the dark appearance") {
            val appearance = AppearanceMock(PLAIN)
            shown(appearance = appearance) {
                val choice = onAllNodesWithText("Dark").onFirst()
                choice.performClick()
                val option = onAllNodesWithText(NAME).onLast()
                option.performClick()
                waitUntil { appearance.records.current().darkTheme == NightRecord.id }
                onNodeWithText("Dark, from you").assertExists()
            }
        }

        test("copies the shown theme and opens the copy") {
            val themes = ThemeMock()
            shown(themes = themes) {
                onNodeWithText(CREATE).performClick()
                waitUntil { themes.schemeOf(COPIED) != null }
                themes.schemeOf(COPIED) shouldBe ColorScheme(name = "My dark theme", isDark = true)
                onNodeWithText("All themes").performClick()
                onNodeWithText(CREATE).assertIsDisplayed()
            }
        }

        test("says that a chosen theme is missing and that an administrator forbids own ones") {
            val record = PLAIN.copy(darkTheme = "gone", areOwnThemesAllowed = false)
            shown(appearance = AppearanceMock(record)) {
                onNodeWithText("The chosen theme is missing. Until it is back, Kide uses its own.").assertExists()
                onNodeWithText("Your administrator does not allow themes of your own.").assertExists()
                onNodeWithText(CREATE).assertIsNotEnabled()
            }
        }

        test("deletes a theme of the user") {
            val themes = ThemeMock(records = listOf(NightRecord))
            shown(themes = themes) {
                press("Delete Night")
                waitUntil { themes.schemeOf(NightRecord.id) == null }
                onNodeWithContentDescription("Delete Dark").assertDoesNotExist()
            }
        }
    }

    context("the files of the themes") {
        test("are written where the user wants them, and a failure is told") {
            val picker = FilePickerMock()
            shown(picker = picker) {
                press(EXPORT)
                waitUntil { picker.saved.isNotEmpty() }
                val saved = picker.saved.getValue("night.yaml")
                saved.decodeToString() shouldBe "name: Night"
                picker.failure = FilePickerFailure.NotWritten
                press(EXPORT)
                waitUntil { isShown(FAILED) }
            }
        }

        test("are read and opened") {
            val file = TextFile(name = "night.yaml", text = "good")
            val themes = ThemeMock(texts = mapOf("good" to ThemeText.Read(Night)))
            shown(themes = themes, picker = FilePickerMock(files = listOf(file))) {
                onNodeWithText("Import").performClick()
                waitUntil { themes.schemeOf(NightRecord.id) == Night }
                onNodeWithText("All themes").assertExists()
            }
        }
    }

    context("the editor of a theme") {
        test("changes the name and a color by its hex value, and takes the color back") {
            val themes = ThemeMock(records = listOf(NightRecord))
            shown(themes = themes) {
                press(EDIT)
                onNode(hasSetTextAction() and hasText(NAME)).performTextReplacement(RENAMED)
                waitUntil { themes.schemeOf(NightRecord.id)?.name == RENAMED }
                fill(label = ACCENT, text = "#ff00")
                themes.baseOf(NightRecord.id) shouldBe Night.base
                fill(label = ACCENT, text = RED)
                waitUntil { themes.baseOf(NightRecord.id)[BaseColor.Accent] == Red }
                press("Reset Accent")
                waitUntil { themes.baseOf(NightRecord.id).isEmpty() }
            }
        }

        test("shows the name again that the theme got back") {
            val themes = ThemeMock(records = listOf(NightRecord))
            shown(themes = themes) {
                press(EDIT)
                onNode(hasSetTextAction() and hasText(NAME)).performTextReplacement(RENAMED)
                waitUntil { countOf(RENAMED) == 2 }
                themes.write(id = NightRecord.id, scheme = Night) shouldBe true
                waitUntil { countOf(NAME) == 2 }
            }
        }

        test("changes a color of the terminal and a single one") {
            val themes = ThemeMock(records = listOf(NightRecord))
            shown(themes = themes) {
                press(EDIT)
                open(BASE)
                open(TERMINAL)
                fill(label = "Hex value of Red", text = RED)
                waitUntil { themes.schemeOf(NightRecord.id)?.terminal == mapOf(TerminalColor.Red to Red) }
                open(TERMINAL)
                open("Single colors")
                fill(label = "Hex value of ${ColorRole.ContentFaint.path}", text = RED)
                waitUntil { themes.schemeOf(NightRecord.id)?.roles == mapOf(ColorRole.ContentFaint to Red) }
            }
        }

        test("changes a color with the picker") {
            val themes = ThemeMock(records = listOf(NightRecord))
            shown(themes = themes) {
                press(EDIT)
                press("Choose Accent")
                val field = onNodeWithContentDescription("Hex color")
                field.performTextReplacement(RED)
                field.performKeyInput { pressKey(Key.Enter) }
                waitUntil { themes.baseOf(NightRecord.id)[BaseColor.Accent] == Red }
            }
        }

        test("takes a color that shines through where one may, and leaves it out elsewhere") {
            val themes = ThemeMock(records = listOf(NightRecord))
            shown(themes = themes) {
                press(EDIT)
                fill(label = ACCENT, text = TRANSLUCENT)
                themes.baseOf(NightRecord.id) shouldBe Night.base
                open(BASE)
                open("Single colors")
                fill(label = "Hex value of ${ColorRole.StrokeDefault.path}", text = TRANSLUCENT)
                waitUntil { themes.schemeOf(NightRecord.id)?.roles == mapOf(ColorRole.StrokeDefault to Translucent) }
                press("Choose ${ColorRole.StrokeDefault.path}")
                onNodeWithContentDescription("Hex color").assertTextContains(value = TRANSLUCENT, ignoreCase = true)
            }
        }

        test("says everything a color of the terminal is hard to read on") {
            val floor = TerminalColors.of(Night.colors).background
            val faint = Night.copy(terminal = mapOf(TerminalColor.Red to floor))
            shown(themes = ThemeMock(records = listOf(ThemeRecord(id = "faint", scheme = faint)))) {
                press(EDIT)
                open(BASE)
                isShown(WEAK) shouldBe false
                open(TERMINAL)
                waitUntil { isShown(WEAK) }
            }
        }

        test("says which color is hard to read on which") {
            val gray = Night.copy(base = mapOf(BaseColor.Subtle to checkNotNull(hexColor("#333333"))))
            shown(themes = ThemeMock(records = listOf(ThemeRecord(id = "gray", scheme = gray)))) {
                press(EDIT)
                waitUntil { onAllNodesWithText(text = WEAK, substring = true).fetchSemanticsNodes().size > 1 }
            }
        }
    }
})
