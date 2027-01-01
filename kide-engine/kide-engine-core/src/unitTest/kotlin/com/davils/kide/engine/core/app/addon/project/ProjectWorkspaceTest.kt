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
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kide.engine.core.domain.model.project.LayoutProblem
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.fileOrNull
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.TAB
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.engineKinds
import com.davils.kide.engine.core.fixture.project.engineWindows
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.project.windowRouter
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.fixture.told
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.Application
import com.davils.kiro.ui.components.docking.layout.DockTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private const val HINT: String = "Choose a page from the menu, or open a tool window at the edge."
private const val NORI: String = "Nori"
private const val NOTE: String = "Note"
private const val PINNED: String = "first pin"
private const val CONTENT: String = "first"
private const val KEPT: String = "workspace.yaml"
private const val PATIENCE: Long = 10_000L

private suspend fun Application.installNote(archives: PluginArchives) {
    plugins.install(archive = archives.signed(), isTrusting = true) shouldBe null
}

private fun WindowHandle.tabs(): List<String> {
    val shown = workspace.shouldNotBeNull()
    val layout = shown.state.value.layout
    return layout.groups.flatMap { group -> group.views }
}

@OptIn(ExperimentalTestApi::class)
private fun Application.openNote(window: WindowHandle) {
    showWindow(window) {
        repeat(2) {
            awaitText(NOTE)
            onAllNodes(hasText(NOTE) and hasClickAction())[0].performClick()
            awaitText(CONTENT)
        }
    }
}

private suspend fun Application.popOut(window: WindowHandle): WindowHandle {
    val [view] = window.tabs()
    window.workspace.shouldNotBeNull().change { layout ->
        layout.move(view = view, target = DockTarget.Window())
    } shouldBe true
    return awaitPart()
}

private suspend fun Application.awaitPart(): WindowHandle {
    val open = awaitWindows(PROJECT_WINDOW, PROJECT_WINDOW)
    return open.first { window -> window.part != null }
}

@OptIn(ExperimentalTestApi::class)
private suspend fun Application.reopen(): WindowHandle {
    val [start] = awaitWindows(START_WINDOW)
    showWindow(start) {
        awaitText(NORI)
        onNodeWithText(NORI).performClick()
        waitUntil(timeoutMillis = PATIENCE) { windowRouter.windows.value.any { window -> window.workspace != null } }
    }
    val open = windowRouter.windows.first { open -> open.any { window -> window.workspace != null } }
    return open.first { window -> window.workspace != null && window.part == null }
}

private suspend fun Workspace.awaitOpen() {
    withTimeout(10.seconds) {
        val filled = state.first { state -> state.layout.shown.isNotEmpty() }
        val shown = filled.views.filter { view -> view.id in filled.layout.shown }
        shown.forEach { view ->
            val _ = view.state.first { state -> state is WorkspaceViewState.Open }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class ProjectWorkspaceTest : FunSpec({
    context("the page of a plugin") {
        test("opens in a tab, which comes to the front when it is chosen again") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.installNote(archives)
                val window = application.createProject(NORI, tempdir(), application.finishOnboarding())
                application.showWindow(window) { awaitText(HINT) }
                application.openNote(window)
                window.tabs().size shouldBe 1
            }
        }
    }

    context("a tool window of a project") {
        test("never becomes a tab, and shows alone in a window of its own") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.installNote(archives)
                val window = application.createProject(NORI, tempdir(), application.finishOnboarding())
                val workspace = window.workspace.shouldNotBeNull()
                val panels = workspace.state.map { state -> state.layout.panels }
                val tool = withTimeout(10.seconds) { panels.first { found -> found.isNotEmpty() } }.single().view
                val _ = workspace.change { layout -> layout.move(view = tool, target = DockTarget.Tab()) }
                window.tabs() shouldBe emptyList()

                workspace.change { layout -> layout.move(view = tool, target = DockTarget.Window()) } shouldBe true
                val part = application.awaitPart()
                application.showWindow(part) {
                    awaitText(PINNED)
                    onAllNodes(TAB).assertCountEquals(0)
                }
            }
        }
    }

    context("a tab in a window of its own") {
        test("belongs to its project, which stays the only one and takes it along when it closes") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.installNote(archives)
                val window = application.createProject(NORI, tempdir(), application.finishOnboarding())
                application.openNote(window)
                val part = application.popOut(window)
                val kinds = application.engineKinds
                kinds.isMain(part) shouldBe false
                kinds.controllerOf(part) shouldBe kinds.controllerOf(window)
                application.showWindow(part) {
                    awaitText(CONTENT)
                    onAllNodes(TAB).assertCountEquals(0)
                }
                application.engineWindows.close(window)
                val _ = application.awaitWindows(START_WINDOW)
            }
        }
    }

    context("the layout of a project") {
        test("comes back with the next start, with the windows and before the plugins are there") {
            val archives = PluginArchives.create()
            val root = tempdir()
            val work = tempdir()
            running(root) { application ->
                application.installNote(archives)
                val window = application.createProject(NORI, work, application.finishOnboarding())
                application.openNote(window)
                val _ = application.popOut(window)
            }
            running(root) { application ->
                val window = application.reopen()
                val part = application.awaitPart()
                window.workspace.shouldNotBeNull().awaitOpen()
                application.showWindow(part) { awaitText(CONTENT) }
            }
        }

        test("starts anew when its file is broken, which is told and kept aside") {
            val root = tempdir()
            val work = tempdir()
            running(root) { application ->
                val _ = application.createProject(NORI, work, application.finishOnboarding())
            }
            val kept = root.fileOrNull(KEPT).shouldNotBeNull()
            kept.writeText("broken")
            running(root) { application ->
                val window = application.reopen()
                val controller = application.engineKinds.controllerOf(window).shouldNotBeNull()
                val state = withTimeout(10.seconds) {
                    controller.state.first { state -> state.project?.layoutProblem != null }
                }
                state.project?.layoutProblem shouldBe LayoutProblem.Refused
                window.tabs() shouldBe emptyList()
                application.told.map { notice -> notice.source } shouldBe listOf(NORI)
                val aside = root.fileOrNull("workspace.refused.yaml").shouldNotBeNull()
                aside.readText() shouldBe "broken"
            }
        }
    }
})
