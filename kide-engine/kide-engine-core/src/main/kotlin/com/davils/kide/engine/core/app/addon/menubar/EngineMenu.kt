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

import com.davils.kide.engine.core.app.OnboardingGate
import com.davils.kide.engine.core.app.addon.project.EngineKinds
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.app.addon.settings.SettingsEntrance
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.domain.model.project.RecentProjects
import com.davils.kide.engine.core.presentation.menubar.MenuBarSource
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.kiro.application.core.domain.map
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

private fun <T> fixed(value: T): LiveValue<T> = MutableStateFlow(value).asLiveValue()

private fun closedOf(recent: RecentProjects, open: List<Project>): List<RecentProject> {
    val shown = open.map { project -> project.path }
    return recent.projects.filterNot { project -> project.isMissing || project.path in shown }
}

internal class EngineMenu(
    private val kinds: EngineKinds,
    private val windows: EngineWindows,
    private val router: WindowRouter,
    private val settings: SettingsEntrance,
    gate: OnboardingGate,
    open: ProjectRepository,
    shelf: RecentProjectRepository,
) : MenuBarSource {
    private val asked: Channel<suspend () -> Unit> = Channel(Channel.UNLIMITED)

    override val ready: LiveValue<Boolean> = gate.passed.asLiveValue()

    override val location: LiveValue<String> = shelf.recent.map { recent -> recent.location }

    override val projects: LiveValue<List<Project>> = open.projects

    override val recent: LiveValue<List<RecentProject>> =
        liveValueOf(combine(flow = shelf.recent.changes, flow2 = projects.changes, transform = ::closedOf)) {
            closedOf(recent = shelf.recent.current(), open = projects.current())
        }

    suspend fun follow() {
        coroutineScope { asked.consumeEach { action -> launch { val _ = attempted { action() } } } }
    }

    override fun projectOf(window: WindowHandle): LiveValue<String?> = fixed(kinds.controllerOf(window)?.key)

    override fun isMenuOpen(window: WindowHandle): LiveValue<Boolean> {
        val controller = kinds.controllerOf(window) ?: return fixed(false)
        return controller.state.asLiveValue().map { state -> state.isMenuOpen }
    }

    override fun windowOf(pages: PageRouter): WindowHandle? {
        val open = router.windows.value
        return open.find { window -> window.pages === pages }
    }

    override fun create(): Unit = ask { windows.create() }

    override fun open(path: String): Unit = ask { windows.open(path) }

    override fun type(): Unit = ask { windows.showStart() }

    override fun showProjects(): Unit = ask { windows.showStart() }

    override fun close(window: WindowHandle): Unit = ask { windows.closeProjectOf(window) }

    override fun focus(project: String): Unit = ask { windows.focusProject(project) }

    override fun settings(route: Route?): Unit = ask { settings.open(route) }

    override fun quit(): Unit = ask { val _ = router.closeAll() }

    override fun toString(): String = "EngineMenu"

    private fun ask(action: suspend () -> Unit) {
        val _ = asked.trySend(action)
    }
}
