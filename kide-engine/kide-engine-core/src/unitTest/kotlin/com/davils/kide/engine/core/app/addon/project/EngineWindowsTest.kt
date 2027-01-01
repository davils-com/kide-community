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

package com.davils.kide.engine.core.app.addon.project

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.draft.DRAFT
import com.davils.kide.engine.core.fixture.draft.openDraft
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.project.awaitPage
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.engineWindows
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.settingsEntrance
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.project.tree
import com.davils.kide.engine.core.fixture.project.windowRouter
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.PluginsRoute
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.start.OnboardingRoute
import com.davils.kide.engine.core.presentation.window.start.ProjectsRoute
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.settings.SettingsWindow
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.Application
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private val NARROW: Dp = 640.dp
private const val PATIENCE: Long = 10_000L
private const val NORI: String = "Nori"
private const val SECOND: String = "Second"
private const val SETTINGS: String = "Settings"
private const val GONE: String = "Directory not found"

private fun WindowHandle.route(): Route? {
    val stack = pages.stack.value
    return stack.page?.route
}

private fun WindowHandle.titleText(): String {
    val message = title.value
    return message.text(Formats(Language.Root))
}

private fun Application.names(): List<String> {
    val open = windowRouter.windows.value
    return open.map { window -> window.kind.id }
}

private fun Application.projects(): List<String> {
    val addons = host.addons
    val projects = addons.find(AddonId(Projects.ADDON), Projects::class).shouldNotBeNull()
    return projects.open.value.map { project -> project.name }
}

private suspend fun Application.awaitProjects(vararg names: String) {
    val addons = host.addons
    val projects = addons.find(AddonId(Projects.ADDON), Projects::class).shouldNotBeNull()
    val _ = withTimeout(10.seconds) {
        projects.open.first { open -> open.map { project -> project.name } == names.toList() }
    }
}

private suspend fun Application.awaitEnd() {
    withTimeout(10.seconds) { host.state.first { state -> state == HostState.Stopped } }
}

@OptIn(ExperimentalTestApi::class)
class EngineWindowsTest : FunSpec({
    context("a project") {
        test("opens in a window of its own, which takes the place of the start window") {
            val work = tempdir()
            running(tempdir()) { application ->
                val window = application.createProject(NORI, work, application.finishOnboarding())
                application.names() shouldBe listOf(PROJECT_WINDOW)
                window.parent shouldBe null
                window.titleText() shouldBe NORI
                application.projects() shouldBe listOf(NORI)
                work.resolve(NORI).tree().keys shouldBe setOf(".kide/project.yaml")
            }
        }

        test("is open once, and its window comes to the front when it is opened again") {
            val work = tempdir()
            running(tempdir()) { application ->
                val window = application.createProject(NORI, work, application.finishOnboarding())
                application.engineWindows.showStart()
                val [_, start] = application.awaitWindows(PROJECT_WINDOW, START_WINDOW)
                application.showWindow(start) {
                    waitUntil { countOf(NORI) > 0 }
                    onNodeWithText(NORI).performClick()
                    waitUntil { application.windowRouter.windows.value.size == 1 }
                }
                application.windowRouter.windows.value shouldBe listOf(window)
            }
        }

        test("leads back to the start window when it is closed, unless another one is open") {
            val work = tempdir()
            running(tempdir()) { application ->
                val first = application.createProject("First", work, application.finishOnboarding())
                application.engineWindows.showStart()
                val [_, start] = application.awaitWindows(PROJECT_WINDOW, START_WINDOW)
                val second = application.createProject(SECOND, work, start)
                application.awaitProjects("First", SECOND)
                application.engineWindows.close(first)
                val _ = application.awaitWindows(PROJECT_WINDOW)
                application.awaitProjects(SECOND)
                application.engineWindows.close(second)
                val [last] = application.awaitWindows(START_WINDOW)
                last.route() shouldBe ProjectsRoute
                application.awaitProjects()
            }
        }

        test("closes from the notice that its directory is gone, and leads back to the list, which says so too") {
            val work = tempdir()
            running(tempdir()) { application ->
                val window = application.createProject(NORI, work, application.finishOnboarding())
                work.resolve(NORI).deleteRecursively() shouldBe true
                application.showWindow(window) {
                    waitUntil(timeoutMillis = PATIENCE) { countOf(GONE) == 1 }
                    onNodeWithText("Close project").performClick()
                    waitUntil(timeoutMillis = PATIENCE) { window !in application.windowRouter.windows.value }
                }
                val [start] = application.awaitWindows(START_WINDOW)
                application.showWindow(start) { waitUntil(timeoutMillis = PATIENCE) { countOf(GONE) == 1 } }
                work.resolve(NORI).exists() shouldBe false
            }
        }

        test("stays, without the start window, when a window opened from it has to stay") {
            val work = tempdir()
            running(tempdir()) { application ->
                val window = application.createProject(NORI, work, application.finishOnboarding())
                val decision = MutableStateFlow(LeaveDecision.Stay)
                val _ = application.openDraft(decision)
                application.engineWindows.close(window)
                application.names() shouldBe listOf(PROJECT_WINDOW, DRAFT)
                application.projects() shouldBe listOf(NORI)
                decision.value = LeaveDecision.Leave
            }
        }

        test("ends Kide when its window was the last one") {
            val work = tempdir()
            running(tempdir()) { application ->
                val window = application.createProject(NORI, work, application.finishOnboarding())
                val _ = application.windowRouter.close(window)
                application.awaitEnd()
            }
        }
    }

    context("the first start") {
        test("leads through the setup, and the next start goes to the projects") {
            val root = tempdir()
            running(root) { application ->
                val [start] = application.awaitWindows(START_WINDOW)
                start.awaitPage { route -> route == OnboardingRoute }
                application.showWindow(start) {
                    onNodeWithText("Welcome to Kide").assertIsDisplayed()
                    onNodeWithText("Next").performClick()
                    waitUntil { countOf("Dark") == 1 }
                    onNodeWithText("Dark").performClick()
                    onNodeWithText("Next").performClick()
                    onNodeWithText("Get started").performClick()
                    waitUntil(timeoutMillis = PATIENCE) { countOf("No projects yet") == 1 }
                }
                val settings = root.configFile("appearance.yaml").readText()
                settings.lowercase() shouldContain "dark"
            }
            running(root) { application ->
                val [start] = application.awaitWindows(START_WINDOW)
                start.awaitPage { route -> route == ProjectsRoute }
                start.route() shouldBe ProjectsRoute
            }
        }

        test("has no settings on any way before it is done, and all of them afterwards") {
            running(tempdir()) { application ->
                val [start] = application.awaitWindows(START_WINDOW)
                start.awaitPage { route -> route == OnboardingRoute }
                application.settingsEntrance.open()
                application.names() shouldBe listOf(START_WINDOW)
                application.showWindow(start) { countOf(SETTINGS) shouldBe 0 }
                val _ = application.finishOnboarding()
                application.showWindow(start) {
                    onNodeWithContentDescription(SETTINGS).performClick()
                    waitUntil(timeoutMillis = PATIENCE) { application.names() == listOf(START_WINDOW, SETTINGS_WINDOW) }
                }
            }
        }

        test("opens the settings for a plugin on the page it names, once the first steps are done") {
            running(tempdir()) { application ->
                val addons = application.host.addons
                val settings = addons.find(AddonId(SettingsWindow.ADDON), SettingsWindow::class).shouldNotBeNull()
                settings.open(PluginsRoute) shouldBe false
                val _ = application.finishOnboarding()
                settings.open(PluginsRoute) shouldBe true
                val [_, window] = application.awaitWindows(START_WINDOW, SETTINGS_WINDOW)
                window.awaitPage { route -> route == PluginsRoute }
            }
        }

        test("shows only the icon of the settings while the window is narrow") {
            running(tempdir()) { application ->
                val start = application.finishOnboarding()
                val label = hasText(SETTINGS)
                application.showWindow(start) {
                    onAllNodes(matcher = label, useUnmergedTree = true).assertCountEquals(1)
                }
                application.showWindow(window = start, width = NARROW) {
                    onNodeWithContentDescription(SETTINGS).assertExists()
                    onAllNodes(matcher = label, useUnmergedTree = true).assertCountEquals(0)
                }
            }
        }

        test("leads from the menu of the projects to the plugins in the settings") {
            running(tempdir()) { application ->
                val start = application.finishOnboarding()
                application.showWindow(start) { onNode(hasText("Plugins") and hasClickAction()).performClick() }
                val [_, settings] = application.awaitWindows(START_WINDOW, SETTINGS_WINDOW)
                settings.awaitPage { route -> route == PluginsRoute }
            }
        }

        test("is skipped where the administrator says so") {
            val shared = tempdir().enforcing(name = "onboarding.yaml", text = "isCompleted: true\n")
            running(root = tempdir(), shared = shared) { application ->
                val [start] = application.awaitWindows(START_WINDOW)
                start.route() shouldBe ProjectsRoute
            }
        }
    }
})
