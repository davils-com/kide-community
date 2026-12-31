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

package com.davils.kide.engine.core.fixture.menubar

import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.presentation.menubar.MenuBarSource
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class MenuBarMock(isReady: Boolean = true) : MenuBarSource {
    val calls: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val readiness: MutableStateFlow<Boolean> = MutableStateFlow(isReady)
    val known: MutableStateFlow<List<RecentProject>> = MutableStateFlow(emptyList())
    val open: MutableStateFlow<List<Project>> = MutableStateFlow(emptyList())
    val shown: MutableStateFlow<String?> = MutableStateFlow(null)
    val expanded: MutableStateFlow<Boolean> = MutableStateFlow(true)
    var window: WindowHandle? = null

    override val ready: LiveValue<Boolean> = readiness.asLiveValue()

    override val location: LiveValue<String> = MutableStateFlow("/home/ada").asLiveValue()

    override val recent: LiveValue<List<RecentProject>> = known.asLiveValue()

    override val projects: LiveValue<List<Project>> = open.asLiveValue()

    override fun projectOf(window: WindowHandle): LiveValue<String?> = shown.asLiveValue()

    override fun isMenuOpen(window: WindowHandle): LiveValue<Boolean> = expanded.asLiveValue()

    override fun windowOf(pages: PageRouter): WindowHandle? = window

    override fun create(): Unit = call("create")

    override fun open(path: String): Unit = call("open $path")

    override fun type(): Unit = call("type")

    override fun showProjects(): Unit = call("projects")

    override fun close(window: WindowHandle): Unit = call("close")

    override fun focus(project: String): Unit = call("focus $project")

    override fun settings(route: Route?): Unit = call("settings ${route ?: "start"}")

    override fun quit(): Unit = call("quit")

    private fun call(name: String) {
        calls.update { known -> known + name }
    }
}
