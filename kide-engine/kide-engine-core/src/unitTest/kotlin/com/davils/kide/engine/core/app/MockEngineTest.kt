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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.mock.OnboardingMock
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.mock.project.ProjectWindowMock
import com.davils.kide.engine.core.data.mock.project.RecentProjectMock
import com.davils.kide.engine.core.data.source.LogSource
import com.davils.kide.engine.core.data.source.OnboardingSource
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.data.source.project.ProjectSource
import com.davils.kide.engine.core.data.source.project.ProjectWindowSource
import com.davils.kide.engine.core.data.source.project.RecentProjectSource
import com.davils.kide.engine.core.fixture.container
import com.davils.kide.engine.core.fixture.fileOrNull
import com.davils.kide.engine.core.fixture.project.awaitPage
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.settingsEntrance
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.PluginsRoute
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.start.ProjectsRoute
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val PROJECT: String = "Observatory"

private val MOCKED: EngineOptions = EngineOptions(isMocked = true)

@OptIn(ExperimentalTestApi::class)
class MockEngineTest : FunSpec({
    context("Kide with sample data") {
        test("replaces every source that reaches outside of its windows") {
            running(tempdir(), options = MOCKED) { application ->
                val container = application.container
                container.get<LogSource>().shouldBeInstanceOf<LogMock>()
                container.get<OnboardingSource>().shouldBeInstanceOf<OnboardingMock>()
                container.get<PluginSource>().shouldBeInstanceOf<PluginMock>()
                container.get<ProjectSource>().shouldBeInstanceOf<ProjectMock>()
                container.get<ProjectWindowSource>().shouldBeInstanceOf<ProjectWindowMock>()
                container.get<RecentProjectSource>().shouldBeInstanceOf<RecentProjectMock>()
            }
        }

        test("opens a project of the samples and lists the plugins, and keeps nothing") {
            val root = tempdir()
            running(root, options = MOCKED) { application ->
                val [start] = application.awaitWindows(START_WINDOW)
                start.awaitPage { route -> route == ProjectsRoute }
                application.showWindow(start) {
                    waitUntil { countOf(PROJECT) == 1 }
                    onNodeWithText(PROJECT).performClick()
                }
                val [project] = application.awaitWindows(PROJECT_WINDOW)
                application.showWindow(project) { waitUntil { countOf(PROJECT) >= 1 } }
                application.settingsEntrance.open(PluginsRoute)
                val [_, settings] = application.awaitWindows(PROJECT_WINDOW, SETTINGS_WINDOW)
                application.showWindow(settings) {
                    waitUntil { countOf("Diagrams") >= 1 }
                    onNodeWithText("Database").assertExists()
                }
            }
            listOf("projects.yaml", "onboarding.yaml", "plugins.yaml").mapNotNull(root::fileOrNull) shouldBe emptyList()
        }
    }
})
