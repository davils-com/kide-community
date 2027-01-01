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

package com.davils.kide.engine.core.app.module

import com.davils.kide.engine.core.app.addon.settings.PluginSettingsFinder
import com.davils.kide.engine.core.fixture.container
import com.davils.kide.engine.core.fixture.modulesIn
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.settingsEntrance
import com.davils.kide.engine.core.fixture.project.windowRouter
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.controller.home.HomeController
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.SettingsWindowController
import com.davils.kide.engine.core.presentation.window.settings.controller.appearance.AppearanceController
import com.davils.kide.engine.core.presentation.window.settings.controller.language.LanguageController
import com.davils.kide.engine.core.presentation.window.settings.controller.log.LogController
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kontext.Profiles
import com.davils.kontext.core.Profile
import com.davils.kontext.core.Scope
import com.davils.kontext.core.ScopeId
import com.davils.kontext.core.ScopeKey
import com.davils.kontext.core.verify
import com.davils.kontext.core.verify.Verification
import com.davils.kontext.core.verifyStatically
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.job
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private val PROFILES: Set<Profile> = setOf(Profiles.LIVE, Profiles.MOCK)

private fun problemsOf(found: Verification): List<Any> = (found as? Verification.Failed)?.problems.orEmpty()

private fun Application.scopeOf(key: ScopeKey, window: WindowHandle): Scope? =
    container.scopeOrNull(ScopeId("${key.value}:${window.id.value}"))

class EngineModuleTest : FunSpec({
    context("the modules of the engine") {
        test("hold everything their constructors need, with services and with mocks") {
            running(tempdir()) { application ->
                val modules = application.modulesIn(tempdir())
                val found = verifyStatically(PROFILES) { modules.forEach { module -> modules(module) } }
                problemsOf(found).shouldBeEmpty()
                found.shouldBeInstanceOf<Verification.Passed>().resolved shouldBeGreaterThan 0
            }
        }

        test("create everything they describe, with services and with mocks") {
            running(tempdir()) { application ->
                val modules = application.modulesIn(tempdir())
                val found = verify(PROFILES) { modules.forEach { module -> modules(module) } }
                problemsOf(found).shouldBeEmpty()
            }
        }
    }

    context("the scope of a window") {
        test("holds the controllers of its pages") {
            running(tempdir()) { application ->
                val [start] = application.awaitWindows(START_WINDOW)
                val pages = application.scopeOf(Scopes.Start, start).shouldNotBeNull()
                val _ = listOf(
                    pages.get<OnboardingController>(),
                    pages.get<ProjectsController>(),
                    pages.get<NewProjectController>(),
                )
                val project = application.createProject("Nori", tempdir(), application.finishOnboarding())
                val work = application.scopeOf(Scopes.Project, project).shouldNotBeNull()
                val _ = listOf(work.get<ProjectController>(), work.get<HomeController>())
                application.settingsEntrance.open()
                val [_, settings] = application.awaitWindows(PROJECT_WINDOW, SETTINGS_WINDOW)
                val draft = application.scopeOf(Scopes.Settings, settings).shouldNotBeNull()
                val _ = listOf(
                    draft.get<SettingsWindowController>(),
                    draft.get<AppearanceController>(),
                    draft.get<LanguageController>(),
                    draft.get<LogController>(),
                    draft.get<PluginsController>(),
                    draft.get<PluginSettingsFinder>(),
                )
            }
        }

        test("closes with its window, and the next one starts anew") {
            running(tempdir()) { application ->
                val _ = application.finishOnboarding()
                application.settingsEntrance.open()
                val [_, first] = application.awaitWindows(START_WINDOW, SETTINGS_WINDOW)
                val scope = application.scopeOf(Scopes.Settings, first).shouldNotBeNull()
                scope.isOpen shouldBe true
                val _ = application.windowRouter.close(first)
                val work = scope.coroutineScope.coroutineContext.job
                withTimeout(10.seconds) { work.join() }
                application.settingsEntrance.open()
                val [_, second] = application.awaitWindows(START_WINDOW, SETTINGS_WINDOW)
                application.scopeOf(Scopes.Settings, first) shouldBe null
                application.scopeOf(Scopes.Settings, second).shouldNotBeNull().isOpen shouldBe true
            }
        }
    }
})
