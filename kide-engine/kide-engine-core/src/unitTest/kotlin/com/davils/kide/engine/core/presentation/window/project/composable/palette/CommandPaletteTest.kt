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

package com.davils.kide.engine.core.presentation.window.project.composable.palette

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import com.davils.kide.engine.core.data.mock.HeadingMock
import com.davils.kide.engine.core.data.mock.project.RecentProjectMock
import com.davils.kide.engine.core.fixture.EnglishHeadings
import com.davils.kide.engine.core.fixture.project.ProjectParts
import com.davils.kide.engine.core.fixture.project.awaitCount
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.note
import com.davils.kide.engine.core.fixture.project.recentProject
import com.davils.kide.engine.core.fixture.project.shownProject
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectLinks
import com.davils.kide.engine.core.presentation.window.settings.AppearanceRoute
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

private const val PAGE: String = "the page of the note in Nori"
private const val NOTE: String = "Note"
private const val OTHER: String = "Second"
private const val PIN: String = "Pin the note"
private const val SORT: String = "Sort the notes"
private const val FIELD: String = "Search for a page, tool window, command or setting"

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.search(controller: ProjectController, query: String) {
    controller.showPalette(isShown = true)
    awaitText("Commands")
    onNode(hasSetTextAction() and isFocused()).performTextInput(query)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.enter() {
    onNode(hasSetTextAction() and isFocused()).performKeyInput { pressKey(Key.Enter) }
}

@OptIn(ExperimentalTestApi::class)
class CommandPaletteTest : FunSpec({
    context("the command palette") {
        test("shows pages, commands, settings and other projects, and says when nothing matches") {
            val recent = RecentProjectMock(listOf(recentProject("Nori"), recentProject(OTHER)))
            val parts = ProjectParts(headings = HeadingMock(EnglishHeadings), recent = recent)
            shownProject(hasNote = true, parts = parts) { controller ->
                controller.showPalette(isShown = true)
                listOf("Pages", "Commands", "Recent projects", "Appearance", OTHER).forEach { text -> awaitText(text) }
                countOf("Font size") shouldBe 0
                onNode(hasSetTextAction() and isFocused()).performTextReplacement("nothing like it")
                awaitText("Nothing found")
            }
        }

        test("opens a page of the menu in a tab and goes away") {
            shownProject(hasNote = true) { controller ->
                search(controller, query = NOTE)
                enter()
                awaitText(PAGE)
                awaitCount(text = FIELD, count = 0)
                controller.state.value.isPaletteShown shouldBe false
            }
        }

        test("runs a command, for which it needs no key") {
            shownProject(hasNote = true) { controller ->
                search(controller, query = "Collapse or expand the menu")
                enter()
                waitUntil { !controller.state.value.isMenuOpen }
            }
        }

        test("shows what plugins add to the menu bar, nothing of it twice") {
            val pinned = MutableStateFlow(0)
            val bar = menu(Menus.Bar) {
                group(label = "Desk") {
                    item(destination = note)
                    action(id = "notes.pin", label = PIN) { _ -> pinned.update { count -> count + 1 } }
                    action(id = "notes.sort", label = SORT, shortcut = shortcut("J", KeyModifier.Primary)) { _ -> }
                }
            }
            shownProject(hasNote = true, bar = bar) { controller ->
                search(controller, query = "the note")
                awaitCount(text = PIN, count = 1)
                countOf(SORT) shouldBe 1
                onNodeWithText(PIN).performClick()
                waitUntil { pinned.value == 1 }
                awaitCount(text = FIELD, count = 0)
                search(controller, query = NOTE)
                onAllNodes(hasText(NOTE) and hasAnyAncestor(isDialog())).assertCountEquals(2)
            }
        }

        test("leads to a setting and to another project") {
            val opened = MutableStateFlow(emptyList<Route>())
            val entered = MutableStateFlow(emptyList<String>())
            val links = ProjectLinks(
                onSettings = { route -> opened.update { known -> known + route } },
                onProject = { path -> entered.update { known -> known + path } },
            )
            val parts = ProjectParts(
                links = links,
                headings = HeadingMock(EnglishHeadings),
                recent = RecentProjectMock(listOf(recentProject(OTHER))),
            )
            shownProject(hasNote = true, parts = parts) { controller ->
                search(controller, query = "Font size")
                enter()
                waitUntil { opened.value == listOf<Route>(AppearanceRoute) }
                awaitCount(text = FIELD, count = 0)
                search(controller, query = OTHER)
                enter()
                waitUntil { entered.value == listOf("/home/ada/$OTHER") }
            }
        }
    }
})
