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

package com.davils.kide.engine.core.app.addon

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescriptionExactly
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.fixture.LiveSession
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.TestTitleBar
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.engine
import com.davils.kide.engine.core.fixture.project.engineKinds
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.viewOf
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.Application
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.titlebar.TitleBar
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.job
import java.io.File

private const val PROJECT: String = "Nori"
private const val TITLE: String = "Pinned notes"
private const val NOTE: String = "/plugins/com.davils.note/note"

private suspend fun Application.openNote(work: File): WindowHandle {
    val archives = PluginArchives.create()
    plugins.install(archive = archives.signed(archives.unsigned()), isTrusting = true) shouldBe null
    val window = createProject(name = PROJECT, location = work, start = finishOnboarding())
    val addons = host.addons
    val router = addons.find(Navigation).shouldNotBeNull()
    router.links.open(text = NOTE, target = LinkTarget.Window(window.id)).isSuccess shouldBe true
    return window
}

@OptIn(ExperimentalTestApi::class)
private suspend fun Application.showBar(
    window: WindowHandle,
    title: String,
    isMocked: Boolean = false,
    test: ComposeUiTest.() -> Unit,
) {
    scoped { scope ->
        val session = LiveSession(application = this, scope = scope)
        val bars = EngineTitleBar(engine = engine, kinds = engineKinds, isMocked = isMocked)
        runComposeUiTest {
            setContent {
                ApplicationThemeProvider(theme = Theme.dark()) {
                    TitleBar(TestTitleBar) {
                        bars.fill(bar = TestTitleBar(this), session = session, window = window, title = title)
                    }
                }
            }
            test()
        }
        val launched = scope.coroutineContext.job
        launched.children.forEach { action -> action.join() }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(label: String) {
    val button = onNode(hasContentDescriptionExactly(label) and hasClickAction())
    waitUntil { button.isDisplayed() }
    button.performClick()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.choose(text: String) {
    awaitText(text)
    onNode(hasText(text) and hasClickAction()).performClick()
}

@OptIn(ExperimentalTestApi::class)
class EngineTitleBarTest : FunSpec({
    context("the title bar") {
        test("of a project shows its name once and leads to the palette, the notices and the settings") {
            running(tempdir()) { application ->
                val window = application.openNote(tempdir())
                val controller = application.engineKinds.controllerOf(window).shouldNotBeNull()
                application.showBar(window = window, title = PROJECT) {
                    awaitText(PROJECT)
                    countOf(PROJECT) shouldBe 1
                    press("Command palette")
                    waitUntil { controller.state.value.isPaletteShown }
                    press("Settings")
                    press("Notices (1)")
                    awaitText("The note is there")
                }
                val open = application.awaitWindows(PROJECT_WINDOW, SETTINGS_WINDOW)
                open.first() shouldBe window
            }
        }

        test("of a project shows the other projects and closes it") {
            running(tempdir()) { application ->
                val window = application.openNote(tempdir())
                application.showBar(window = window, title = PROJECT) {
                    press("Project $PROJECT")
                    choose("Show projects")
                }
                val _ = application.awaitWindows(PROJECT_WINDOW, START_WINDOW)
                application.showBar(window = window, title = PROJECT) {
                    press("Project $PROJECT")
                    choose("Close project")
                }
                val _ = application.awaitWindows(START_WINDOW)
            }
        }

        test("of a window of its own shows what is in it and leads back into the project") {
            running(tempdir()) { application ->
                val window = application.openNote(tempdir())
                val view = window.viewOf(NOTE).id
                val workspace = window.workspace.shouldNotBeNull()
                workspace.change { layout -> layout.move(view = view, target = DockTarget.Window()) } shouldBe true
                val open = application.awaitWindows(PROJECT_WINDOW, PROJECT_WINDOW)
                val part = open.first { found -> found.part != null }
                application.showBar(window = part, title = TITLE) {
                    awaitText(TITLE)
                    countOf(PROJECT) shouldBe 0
                    choose("Back to the project")
                }
                application.awaitWindows(PROJECT_WINDOW) shouldBe listOf(window)
            }
        }

        test("of every window says when Kide shows sample data") {
            running(tempdir()) { application ->
                val start = application.finishOnboarding()
                application.showBar(window = start, title = TITLE, isMocked = true) { awaitText("Sample data") }
            }
        }

        test("of any other window shows its title and nothing else") {
            running(tempdir()) { application ->
                val start = application.finishOnboarding()
                application.showBar(window = start, title = TITLE) {
                    awaitText(TITLE)
                    onNode(hasContentDescriptionExactly("Settings")).assertDoesNotExist()
                }
            }
        }
    }
})
