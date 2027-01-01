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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import com.davils.kide.engine.core.app.EngineShell
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.fixture.controller.homeControllerOf
import com.davils.kide.engine.core.fixture.controller.pluginsControllerOf
import com.davils.kide.engine.core.fixture.draft.DRAFT
import com.davils.kide.engine.core.fixture.draft.DraftRoute
import com.davils.kide.engine.core.fixture.draft.draftPage
import com.davils.kide.engine.core.fixture.plugin.NoteRoute
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.window.project.HomeRoute
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.homeDestination
import com.davils.kide.engine.core.presentation.window.project.projectWindow
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.project.currentProject
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.outcome.getOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val PLACE: String = "/home/ada/Nori"
private const val NOTE: String = "Note"
internal const val FIELD: String = "field"

internal suspend fun openedIn(projects: ProjectRepository): String {
    val opened = projects.open(PLACE)
    return opened.getOrNull().shouldNotBeNull().key
}

internal val note = destination<NoteRoute, PluginsController>(id = "note", path = "note") {
    decode { NoteRoute }
    title { _ -> NOTE }
    controller { _ -> pluginsControllerOf(PluginRepository(PluginMock())) }
    content { _ ->
        Column {
            BasicText("the page of the note in ${currentProject()?.name.orEmpty()}")
            BasicTextField(state = rememberTextFieldState(), modifier = Modifier.testTag(FIELD))
        }
    }
}

@OptIn(ExperimentalTestApi::class)
internal suspend fun shownProject(
    hasNote: Boolean,
    source: ProjectMock = ProjectMock(),
    parts: ProjectParts = ProjectParts(),
    width: Dp = Dp.Unspecified,
    bar: Menu? = null,
    test: ComposeUiTest.(controller: ProjectController) -> Unit,
) {
    scoped { scope ->
        val projects = ProjectRepository(source)
        val key = openedIn(projects)
        val waiting = draftPage(MutableStateFlow(LeaveDecision.Leave))
        val home = homeDestination(titleOf = { "Nori" }) { context ->
            homeControllerOf(key = context.route.project, projects = projects)
        }
        val kind = projectWindow(home = home, layoutOf = { null }, sizeOf = { null }) { found, _ ->
            parts.controllerOf(key = found, projects = projects)
        }
        val navigation = testNavigation(scope) {
            windows(windowKind<NoController>(id = DRAFT) { start(waiting, DraftRoute) }, kind)
            destinations(waiting, home, note)
            if (hasNote) menu(Menus.Main) { item(destination = note, icon = IconKey("activity")) }
            bar?.let { described -> menus(described) }
        }
        val opened = navigation.router.windows.open(kind = kind, route = HomeRoute(key))
        val window = opened.shouldBeInstanceOf<WindowOpenResult.Opened>().window
        val controller = window.controllerOf(kind).shouldNotBeNull()
        controller.key shouldBe key
        runComposeUiTest {
            setContent {
                ApplicationThemeProvider(theme = Theme.dark()) {
                    Box(Modifier.width(width)) {
                        WindowContent(router = navigation.router, window = window, shell = EngineShell())
                    }
                }
            }
            test(controller)
        }
        val _ = navigation.stop()
    }
}
