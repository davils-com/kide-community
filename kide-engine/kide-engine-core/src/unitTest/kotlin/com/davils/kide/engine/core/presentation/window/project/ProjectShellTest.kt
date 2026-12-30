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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.app.EngineShell
import com.davils.kide.engine.core.app.addon.project.projectControllerOf
import com.davils.kide.engine.core.app.addon.settings.pluginsControllerOf
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.fixture.draft.DRAFT
import com.davils.kide.engine.core.fixture.draft.DraftRoute
import com.davils.kide.engine.core.fixture.draft.draftPage
import com.davils.kide.engine.core.fixture.plugin.NoteRoute
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.window.project.composable.ProjectMenu
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.project.currentProject
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.atomic.AtomicInteger

private const val PAGE: String = "the page of the note in Nori"
private const val GONE: String = "Directory not found"
private const val PLACE: String = "/home/ada/Nori"
private const val NOTE: String = "Note"
private const val CLOSE: String = "Close project"
private const val TYPED: String = "not saved yet"

private suspend fun openedIn(projects: ProjectRepository): String {
    val opened = projects.open(PLACE)
    return opened.getOrNull().shouldNotBeNull().key
}

private val note = destination<NoteRoute, PluginsController>(id = "note", path = "note") {
    decode { NoteRoute }
    title { _ -> NOTE }
    controller { _ -> pluginsControllerOf(PluginRepository(PluginMock())) }
    content { _ ->
        Column {
            BasicText("the page of the note in ${currentProject()?.name.orEmpty()}")
            BasicTextField(rememberTextFieldState())
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private suspend fun shown(
    hasNote: Boolean,
    source: ProjectMock = ProjectMock(),
    onClose: () -> Unit = {},
    test: ComposeUiTest.() -> Unit,
) {
    scoped { scope ->
        val projects = ProjectRepository(source)
        val key = openedIn(projects)
        val waiting = draftPage(MutableStateFlow(LeaveDecision.Leave))
        val home = homeDestination(titleOf = { "Nori" }) { context ->
            projectControllerOf(key = context.route.project, projects = projects)
        }
        val kind = projectWindow(home) { found ->
            projectControllerOf(key = found, projects = projects, onClose = onClose)
        }
        val navigation = testNavigation(scope) {
            windows(windowKind<NoController>(id = DRAFT) { start(waiting, DraftRoute) }, kind)
            destinations(waiting, home, note)
            if (hasNote) menu(Menus.Main) { item(destination = note, icon = IconKey("activity")) }
        }
        val opened = navigation.router.windows.open(kind = kind, route = HomeRoute(key))
        val window = opened.shouldBeInstanceOf<WindowOpenResult.Opened>().window
        window.controllerOf(kind)?.key shouldBe key
        runComposeUiTest {
            setContent {
                ApplicationThemeProvider(theme = Theme.dark()) {
                    WindowContent(router = navigation.router, window = window, shell = EngineShell())
                }
            }
            test()
        }
        val _ = navigation.stop()
    }
}

@OptIn(ExperimentalTestApi::class)
class ProjectShellTest : FunSpec({
    context("the window of a project") {
        test("shows a menu as soon as a plugin adds a page, which knows its project") {
            shown(hasNote = true) {
                onNode(hasText(NOTE) and hasClickAction()).performClick()
                waitUntil { onAllNodes(hasText(PAGE)).fetchSemanticsNodes().size == 1 }
            }
        }

        test("says which project it is while no plugin adds a page") {
            shown(hasNote = false) {
                onNodeWithText("Nori").assertIsDisplayed()
                onNodeWithText(PLACE).assertIsDisplayed()
            }
        }
    }

    context("a directory that is gone") {
        test("is told above the page, which keeps what was typed into it, until it is back") {
            val source = ProjectMock()
            shown(hasNote = true, source = source) {
                onNode(hasText(NOTE) and hasClickAction()).performClick()
                onNode(hasSetTextAction()).performTextInput(TYPED)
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
            shown(hasNote = false, source = source, onClose = { val _ = closes.incrementAndGet() }) {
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
            val controller = projectControllerOf(key = key, projects = projects)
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
