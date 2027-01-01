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

package com.davils.kide.engine.core.app.addon.settings

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeysDown
import com.davils.kide.engine.core.fixture.PrimaryKey
import com.davils.kide.engine.core.fixture.project.awaitPage
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.project.windowRouter
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.appearanceDestination
import com.davils.kide.engine.core.presentation.window.settings.settingsWindow
import com.davils.kide.engine.core.presentation.window.start.OnboardingRoute
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val PATIENCE: Long = 15_000

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.pressSettings() {
    onRoot().performKeyInput {
        withKeysDown(listOf(PrimaryKey, Key.AltLeft)) { pressKey(Key.S) }
    }
}

@OptIn(ExperimentalTestApi::class)
class SettingsAddonTest : FunSpec({
    context("the settings") {
        test("have one window of their own") {
            val start = appearanceDestination { error("nobody opens the page") }
            val window = settingsWindow(start = start) { error("nobody opens the window") }
            window.id shouldBe SETTINGS_WINDOW
            window.instances shouldBe WindowInstances.Single
        }

        test("are found by the navigation of the engine") {
            running(tempdir()) { application ->
                val _ = application.createProject("Nori", tempdir(), application.finishOnboarding())
                val addons = application.host.addons
                val router = addons.find(Navigation).shouldNotBeNull()
                val opened = listOf("appearance", "language", "log").map { page ->
                    router.links.open("/settings/$page")
                }
                opened.filterIsInstance<LinkResult.Navigated>().size shouldBe opened.size
            }
        }

        test("open with their keys once the onboarding is done, and no other action has their id") {
            running(tempdir()) { application ->
                val router = application.windowRouter
                val [start] = application.awaitWindows(START_WINDOW)
                start.awaitPage { route -> route == OnboardingRoute }
                application.showWindow(start) {
                    pressSettings()
                    waitForIdle()
                    router.windows.value.size shouldBe 1
                }
                val _ = application.finishOnboarding()
                application.showWindow(start) {
                    pressSettings()
                    waitUntil(timeoutMillis = PATIENCE) { router.windows.value.size == 2 }
                }
                val addons = application.host.addons
                val keymap = addons.find(Shortcuts).shouldNotBeNull()
                val findings = keymap.findings.value
                findings.none { finding -> finding.kind == FindingKind.DuplicateAction } shouldBe true
            }
        }
    }
})
