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

import com.davils.kide.engine.core.app.EngineContainer
import com.davils.kide.engine.core.app.OnboardingGate
import com.davils.kide.engine.core.app.ProjectKey
import com.davils.kide.engine.core.app.addon.settings.SettingsDestinations
import com.davils.kide.engine.core.data.source.project.ProjectWindowSource
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.projectWindow
import com.davils.kide.engine.core.presentation.window.settings.SettingsWindowController
import com.davils.kide.engine.core.presentation.window.settings.settingsWindow
import com.davils.kide.engine.core.presentation.window.start.startWindow
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.workspace.part

internal class EngineKinds(engine: EngineContainer, gate: OnboardingGate) {
    private val source: ProjectWindowSource by lazy { engine.get() }

    val pages: EngineDestinations = EngineDestinations(engine)

    val settingsPages: SettingsDestinations = SettingsDestinations(engine)

    val start: WindowKind<*> =
        startWindow(projects = pages.projects, onboardingDue = gate.due, sizes = { source.startSize })

    val project: WindowKind<ProjectController> = projectWindow(
        home = pages.home,
        layoutOf = { key -> source.layoutOf(key) },
        sizeOf = { key -> source.sizeOf(key) },
    ) { key, window ->
        source.show(window = window.id, key = key)
        engine.projectOf(window, ProjectKey(key)).get()
    }

    val settings: WindowKind<SettingsWindowController> =
        settingsWindow(start = settingsPages.appearance) { window -> engine.settingsOf(window).get() }

    fun isMain(window: WindowHandle): Boolean = window.part == null && (window.kind == start || window.kind == project)

    fun hasMenuBar(window: WindowHandle): Boolean = window.part == null && window.kind == project

    fun controllerOf(window: WindowHandle): ProjectController? = window.controllerOf(project)
}
