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

package com.davils.kide.engine.core.app.addon.menubar

import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.engine.core.fixture.menubar.await
import com.davils.kide.engine.core.fixture.menubar.awaitAction
import com.davils.kide.engine.core.fixture.menubar.texts
import com.davils.kide.engine.core.fixture.project.awaitPage
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.engineMenu
import com.davils.kide.engine.core.fixture.project.engineWindows
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.menuBarOf
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.LogRoute
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.start.NewProjectRoute
import com.davils.kide.engine.core.presentation.window.start.ProjectsRoute
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.sdk.core.project.Projects
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 10.seconds

private const val NORI: String = "Nori"

private const val KASSE: String = "Kasse"

private const val FILE: String = "File"

private const val RECENT: String = "Recently opened"

@OptIn(ExperimentalTestApi::class)
class EngineMenuTest : FunSpec({
    context("what the menu bar does in Kide") {
        test("rests until Kide is set up") {
            running(tempdir()) { application ->
                val menu = application.engineMenu
                menu.ready.current() shouldBe false
                val _ = application.finishOnboarding()
                withTimeout(PATIENCE) { menu.ready.changes.first { isReady -> isReady } } shouldBe true
                menu.location.current().isNotBlank() shouldBe true
            }
        }

        test("leads to a new project and to the settings") {
            running(tempdir()) { application ->
                val start = application.finishOnboarding()
                application.engineMenu.create()
                start.awaitPage { route -> route == NewProjectRoute }
                val _ = start.pages.back()
                start.awaitPage { route -> route == ProjectsRoute }
                application.engineMenu.settings(LogRoute)
                val [_, settings] = application.awaitWindows(START_WINDOW, SETTINGS_WINDOW)
                settings.awaitPage { route -> route == LogRoute }
            }
        }

        test("opens a project it knows, and closes it") {
            val work = tempdir()
            running(tempdir()) { application ->
                val menu = application.engineMenu
                val first = application.createProject(NORI, work, application.finishOnboarding())
                menu.showProjects()
                val [_, start] = application.awaitWindows(PROJECT_WINDOW, START_WINDOW)
                val second = application.createProject(KASSE, work, start)
                val _ = application.awaitWindows(PROJECT_WINDOW, PROJECT_WINDOW)
                val bar = application.menuBarOf(second)
                val open = bar.awaitAction("Window", "Open projects", KASSE) { action -> action.isOn }
                open.isEnabled shouldBe true
                menu.close(first)
                application.awaitWindows(PROJECT_WINDOW) shouldBe listOf(second)
                bar.run(bar.awaitAction(FILE, RECENT, NORI)) shouldBe true
                val _ = application.awaitWindows(PROJECT_WINDOW, PROJECT_WINDOW)
                val key = menu.projectOf(second).current()
                menu.focus(key.shouldNotBeNull())
                val nothing = bar.await { nodes -> nodes.texts(FILE, RECENT) != listOf(NORI) }
                nothing.texts(FILE, RECENT) shouldBe listOf("Nothing opened before")
            }
        }

        test("knows the project and the menu of a window") {
            val work = tempdir()
            running(tempdir()) { application ->
                val menu = application.engineMenu
                val window = application.createProject(NORI, work, application.finishOnboarding())
                menu.windowOf(window.pages) shouldBe window
                menu.isMenuOpen(window).current() shouldBe true
                application.engineWindows.hasMenuBar(window) shouldBe true
                val addons = application.host.addons
                val projects = addons.find(AddonId(Projects.ADDON), Projects::class).shouldNotBeNull()
                projects.of(window).current()?.name shouldBe NORI
                menu.settings()
                val [_, settings] = application.awaitWindows(PROJECT_WINDOW, SETTINGS_WINDOW)
                projects.of(settings).current() shouldBe null
                menu.isMenuOpen(settings).current() shouldBe false
                menu.projectOf(settings).current() shouldBe null
                application.engineWindows.hasMenuBar(settings) shouldBe false
                "$menu" shouldBe "EngineMenu"
            }
        }

        test("ends Kide") {
            running(tempdir()) { application ->
                val _ = application.finishOnboarding()
                application.engineMenu.quit()
                withTimeout(PATIENCE) { application.host.state.first { state -> state == HostState.Stopped } }
            }
        }
    }
})
