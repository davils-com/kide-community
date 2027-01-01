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

package com.davils.kide.engine.core.app.addon.plugin

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.plugin.AddingPlugin
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.contributions
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.engineWindows
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.settingsEntrance
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.project.windowRouter
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.AppearanceRoute
import com.davils.kide.engine.core.presentation.window.settings.LanguageRoute
import com.davils.kide.engine.core.presentation.window.settings.LogRoute
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.core.Application
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

private const val ID: String = "com.davils.adding"
private const val PAGES: String = "kide.pages"
private const val NORI: String = "Nori"
private const val FIRST: String = "com.davils.a"
private const val NOTHING: String = "0 of 0"
private const val APPLY: String = "Apply"
private const val PATIENCE: Long = 10_000L

private fun Application.kinds(): List<String> = windowRouter.windows.value.map { window -> window.kind.id }

private suspend fun Application.add(archives: PluginArchives, id: String = ID) {
    val archive = archives.unsigned(id = id, entry = AddingPlugin::class, capabilities = PAGES)
    plugins.install(archive = archives.signed(archive), isTrusting = true) shouldBe null
}

@OptIn(ExperimentalTestApi::class)
private suspend fun Application.showsSettings(route: Route, action: String, isChanging: Boolean) {
    settingsEntrance.open(route)
    val [_, window] = awaitWindows(START_WINDOW, SETTINGS_WINDOW)
    showWindow(window) {
        waitUntil { countOf(action) == 1 }
        onNodeWithText(action).performClick()
        waitForIdle()
        if (isChanging) waitUntil { countOf(APPLY) == 1 }
        countOf(APPLY) shouldBe listOf(1).count { isChanging }
        if (isChanging) onNodeWithText("Reset").performClick()
        waitUntil { countOf(APPLY) == 0 }
    }
    val _ = windowRouter.close(window)
    val _ = awaitWindows(START_WINDOW)
}

@OptIn(ExperimentalTestApi::class)
class PluginContributionsTest : FunSpec({
    context("what a plugin adds to the page with the projects") {
        test("stands there under its name, searches the list and opens a project") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.add(archives)
                val first = application.createProject(NORI, tempdir(), application.finishOnboarding())
                application.engineWindows.close(first)
                val [start] = application.awaitWindows(START_WINDOW)
                application.showWindow(start) {
                    waitUntil { countOf("1 of 1") == 1 }
                    countOf("Note") shouldBe 1
                    onNodeWithText("Find").performClick()
                    waitUntil { countOf(NORI) == 2 }
                    onNodeWithText("Open $NORI").performClick()
                    waitUntil(timeoutMillis = PATIENCE) { application.kinds() == listOf(PROJECT_WINDOW) }
                }
            }
        }

        test("goes when the plugin is switched off, and follows the ids of the plugins") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val start = application.finishOnboarding()
                application.add(archives, id = "com.davils.b")
                application.add(archives, id = FIRST)
                val shown = application.contributions.current().map { contribution -> contribution.injection.plugin }
                shown.distinct() shouldBe listOf(FIRST, "com.davils.b")
                application.plugins.enable(id = FIRST, isEnabled = false) shouldBe null
                application.showWindow(start) { waitUntil { countOf(NOTHING) == 1 } }
            }
        }
    }

    context("what a plugin adds to the other pages") {
        test("names a new project, and reads and closes an open one") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.add(archives)
                val start = application.finishOnboarding()
                application.showWindow(start) {
                    onNodeWithText("New project").performClick()
                    waitUntil { countOf("Name it") == 1 }
                    onNodeWithText("Name it").performClick()
                    waitUntil { countOf(NORI) == 1 }
                    onNodeWithText("Cancel").performClick()
                    waitUntil { countOf(NOTHING) == 1 }
                }
                val window = application.createProject(name = NORI, location = tempdir(), start = start)
                application.showWindow(window) {
                    waitUntil { countOf("About $NORI") == 1 }
                    onNodeWithText("Leave").performClick()
                    waitUntil(timeoutMillis = PATIENCE) { application.kinds() == listOf(START_WINDOW) }
                }
            }
        }

        test("changes the settings as a draft, and nothing the administrator decided") {
            val archives = PluginArchives.create()
            val shared = tempdir().enforcing(name = "appearance.yaml", text = "textScale: 1.0\n")
            running(root = tempdir(), shared = shared) { application ->
                application.add(archives)
                val _ = application.finishOnboarding()
                application.showsSettings(route = AppearanceRoute, action = "Larger", isChanging = false)
                application.showsSettings(route = LanguageRoute, action = "German", isChanging = true)
                application.showsSettings(route = LogRoute, action = "Everything", isChanging = true)
            }
        }
    }
})
