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

package com.davils.kide.engine.core.presentation.window.project

import androidx.compose.foundation.layout.width
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.fixture.project.FIELD
import com.davils.kide.engine.core.fixture.project.ProjectParts
import com.davils.kide.engine.core.fixture.project.TAB
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.openedIn
import com.davils.kide.engine.core.fixture.project.shownProject
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.window.project.composable.ProjectMenu
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectLinks
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.util.concurrent.atomic.AtomicInteger

private const val PAGE: String = "the page of the note in Nori"
private const val GONE: String = "Directory not found"
private const val PLACE: String = "/home/ada/Nori"
private const val NOTE: String = "Note"
private const val CLOSE: String = "Close project"
private const val TYPED: String = "not saved yet"
private const val WIDE: Float = 300f

private fun ProjectMock.menu(): MenuShapeRecord = records.current().single().menu

@OptIn(ExperimentalTestApi::class)
class ProjectShellTest : FunSpec({
    context("the window of a project") {
        test("shows a menu as soon as a plugin adds a page, which knows its project") {
            shownProject(hasNote = true) {
                onNode(hasText(NOTE) and hasClickAction()).performClick()
                waitUntil { onAllNodes(hasText(PAGE)).fetchSemanticsNodes().size == 1 }
            }
        }

        test("says which project it is while no plugin adds a page") {
            shownProject(hasNote = false) {
                onNodeWithText("Nori").assertIsDisplayed()
                onNodeWithText(PLACE).assertIsDisplayed()
            }
        }
    }

    context("the menu of a project") {
        test("opens a page in a tab, which comes to the front when the page is chosen again") {
            shownProject(hasNote = true) {
                repeat(2) { onAllNodes(hasText(NOTE) and hasClickAction())[0].performClick() }
                waitUntil { countOf(PAGE) == 1 }
                onAllNodes(TAB).assertCountEquals(1)
            }
        }

        test("finds its entries with the search") {
            shownProject(hasNote = true) {
                val field = onNodeWithContentDescription("Search the menu")
                field.performTextInput("nothing like it")
                waitUntil { countOf("Nothing found in the menu") == 1 }
                field.performTextReplacement("not")
                field.performKeyInput { pressKey(Key.Enter) }
                waitUntil { countOf(PAGE) == 1 }
                onAllNodes(hasSetTextAction() and hasText("not")).assertCountEquals(0)
            }
        }

        test("leaves its icons in a narrow window, which open a page as well") {
            val source = ProjectMock()
            shownProject(hasNote = true, source = source, width = 500.dp) { controller ->
                waitUntil { !controller.state.value.isMenuOpen }
                waitForIdle()
                val icon = onNode(hasClickAction() and (hasText(NOTE) or hasContentDescription(NOTE)))
                icon.assertIsDisplayed()
                icon.performClick()
                waitUntil { countOf(PAGE) == 1 }
                source.menu() shouldBe MenuShapeRecord()
            }
        }

        test("collapses to its icons and opens again with the button at its top, which keeps its place") {
            shownProject(hasNote = true) { controller ->
                val collapse = onNodeWithContentDescription("Collapse the menu")
                val place = collapse.getBoundsInRoot()
                collapse.performClick()
                waitUntil { !controller.state.value.isMenuOpen }
                waitForIdle()
                val expand = onNodeWithContentDescription("Expand the menu")
                expand.getBoundsInRoot() shouldBe place
                expand.performClick()
                waitUntil { controller.state.value.isMenuOpen }
            }
        }

        test("opens from its icons with the search") {
            shownProject(hasNote = true) { controller ->
                controller.toggleMenu()
                waitForIdle()
                onNodeWithContentDescription("Search the menu").performClick()
                waitUntil { controller.state.value.isMenuOpen }
            }
        }

        test("is as wide as the user pulls it, and collapses at its edge") {
            val source = ProjectMock()
            shownProject(hasNote = true, source = source) { controller ->
                val edge = onNodeWithContentDescription("Resize the sidebar")
                edge.performSemanticsAction(SemanticsActions.SetProgress) { resize -> resize(WIDE) }
                waitUntil { source.menu() == MenuShapeRecord(width = WIDE.toInt()) }
                edge.performSemanticsAction(SemanticsActions.SetProgress) { resize -> resize(0f) }
                waitUntil { source.menu() == MenuShapeRecord(width = WIDE.toInt(), isOpen = false) }
                controller.state.value.isMenuOpen shouldBe false
            }
        }

        test("comes back as the user left it") {
            val source = ProjectMock()
            val key = openedIn(ProjectRepository(source))
            source.keepMenu(key = key, menu = MenuShapeRecord(width = WIDE.toInt(), isOpen = false))
            shownProject(hasNote = true, source = source) { controller ->
                waitForIdle()
                controller.state.value.isMenuOpen shouldBe false
                controller.toggleMenu()
                waitForIdle()
                val edge = onNodeWithContentDescription("Resize the sidebar")
                val node = edge.fetchSemanticsNode()
                node.config[SemanticsProperties.ProgressBarRangeInfo].current shouldBe WIDE
            }
        }
    }

    context("a directory that is gone") {
        test("is told above the page, which keeps what was typed into it, until it is back") {
            val source = ProjectMock()
            shownProject(hasNote = true, source = source) {
                onNode(hasText(NOTE) and hasClickAction()).performClick()
                onNodeWithTag(FIELD).performTextInput(TYPED)
                source.lose(isMissing = true)
                waitUntil { countOf(GONE) == 1 }
                onNodeWithText(PLACE).assertIsDisplayed()
                onNodeWithText(TYPED).assertIsDisplayed()
                source.lose(isMissing = false)
                waitUntil { countOf(GONE) == 0 }
                onNodeWithText(TYPED).assertIsDisplayed()
            }
        }

        test("lets the user close the project") {
            val source = ProjectMock()
            val closes = AtomicInteger()
            val closing = ProjectParts(links = ProjectLinks(onClose = { val _ = closes.incrementAndGet() }))
            shownProject(hasNote = false, source = source, parts = closing) {
                source.lose(isMissing = true)
                waitUntil { countOf(GONE) == 1 }
                onNodeWithText(CLOSE).performClick()
                waitUntil { closes.get() == 1 }
            }
        }
    }

    context("the menu in the title bar") {
        test("shows the projects and closes this one") {
            val projects = ProjectRepository(ProjectMock())
            val key = openedIn(projects)
            val controller = ProjectParts().controllerOf(key = key, projects = projects)
            val shows = AtomicInteger()
            val closes = AtomicInteger()
            started(controller) {
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            ProjectMenu(
                                controller = controller,
                                onShow = { val _ = shows.incrementAndGet() },
                                onClose = { val _ = closes.incrementAndGet() },
                            )
                        }
                    }
                    listOf("Show projects", CLOSE).forEach { entry ->
                        onNodeWithContentDescription("Project Nori").performClick()
                        onNodeWithText(entry).performClick()
                    }
                    waitUntil { shows.get() == 1 && closes.get() == 1 }
                }
            }
        }
    }
})
