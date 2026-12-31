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

import androidx.compose.runtime.key
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.ProjectProblem
import com.davils.kide.engine.core.domain.usecase.project.OpenProject
import com.davils.kide.engine.core.presentation.window.project.HomeRoute
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectLinks
import com.davils.kide.engine.core.presentation.window.project.projectWindow
import com.davils.kide.engine.core.presentation.window.start.NewProjectRoute
import com.davils.kide.engine.core.presentation.window.start.startWindow
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val SINGLE: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal class EngineWindows(
    private val access: EngineAccess,
    onboardingDue: StateFlow<Boolean>,
) {
    private val turn: Mutex = Mutex()
    private val entered: Channel<Unit> = Channel(Channel.CONFLATED)
    private val leaving: Channel<String> = Channel(Channel.UNLIMITED)
    val pages: EngineDestinations = EngineDestinations(
        access = access,
        entrance = ::enter,
        leave = ::leave,
    )
    val start: WindowKind<*> = startWindow(
        projects = pages.projects,
        onboardingDue = onboardingDue,
    )
    private val open: List<WindowHandle> get() = access.windows.windows.value
    val project: WindowKind<ProjectController> = projectWindow(
        home = pages.home,
        layoutOf = { key -> access.service.layoutOf(key) },
    ) { key, window ->
        access.service.show(window = window.id, key = key)
        projectControllerOf(
            key = key,
            projects = access.projects,
            notices = access.notices,
            headings = access.settings.headings,
            recent = access.recent,
            links = linksOf(key = key, window = window),
        )
    }

    fun isMain(window: WindowHandle): Boolean = window.part == null && (window.kind == start || window.kind == project)

    fun hasMenuBar(window: WindowHandle): Boolean = window.part == null && window.kind == project

    fun controllerOf(window: WindowHandle): ProjectController? = window.controllerOf(project)

    suspend fun follow() {
        coroutineScope {
            launch { access.windows.focused.collectLatest(::focus) }
            launch { entered.consumeEach { leaveStart() } }
            launch { leaving.consumeEach { key -> windowOf(key)?.let { window -> close(window) } } }
            access.windows.windows.collect { release() }
        }
    }

    suspend fun showStart() {
        val _ = access.windows.open(start)
    }

    suspend fun create() {
        showStart()
        val window = open.find { window -> window.kind == start } ?: return
        val _ = window.pages.navigate(NewProjectRoute, SINGLE)
    }

    suspend fun open(path: String) {
        val open = OpenProject(projects = access.projects, recent = access.recent)
        if (enter { open(path) } != null) showStart()
    }

    suspend fun closeProjectOf(window: WindowHandle) {
        val key = keyOf(window) ?: return
        windowOf(key)?.let { found -> close(found) }
    }

    fun focusProject(key: String) {
        val _ = windowOf(key)?.let(access.windows::focus)
    }

    suspend fun close(window: WindowHandle) {
        turn.withLock {
            val isOnly = open.count(::isMain) == 1
            if (isOnly) showStart()
            val closed = access.windows.close(window)
            if (isOnly && closed is WindowCloseResult.Refused) closeStart()
        }
    }

    private fun linksOf(key: String, window: WindowHandle): ProjectLinks = ProjectLinks(
        onClose = { leave(key) },
        onOpen = { route -> val _ = window.workspace?.open(route) },
        onSettings = { route -> access.settings.open(route) },
        onProject = ::open,
    )

    private fun leave(key: String) {
        val _ = leaving.trySend(key)
    }

    private suspend fun focus(window: WindowHandle?) {
        access.service.focus(window?.let(::keyOf))
        access.service.check()
    }

    private suspend fun enter(find: suspend () -> Outcome<Project, ProjectProblem>): ProjectProblem? = turn.withLock {
        when (val found = find()) {
            is Outcome.Failure -> found.failure
            is Outcome.Success -> show(found.value.key)
        }
    }

    private suspend fun show(key: String): ProjectProblem? {
        val isShown = windowOf(key)?.let(access.windows::focus) ?: isOpened(key)
        if (isShown) entered.send(Unit)
        return ProjectProblem.Failed.takeUnless { isShown }
    }

    private suspend fun isOpened(key: String): Boolean {
        val opened = access.windows.open(kind = project, route = HomeRoute(key))
        if (!opened.isSuccess) access.projects.close(key)
        return opened.isSuccess
    }

    private suspend fun leaveStart() {
        turn.withLock { if (open.any { window -> keyOf(window) != null }) closeStart() }
    }

    private suspend fun closeStart() {
        val window = open.find { window -> window.kind == start } ?: return
        val _ = access.windows.close(window)
    }

    private suspend fun release() {
        turn.withLock {
            val shown = open.mapNotNull(::keyOf)
            val known = access.projects.projects.current()
            val left = known.filterNot { project -> project.key in shown }
            left.forEach { project -> access.projects.close(project.key) }
        }
    }

    private fun windowOf(key: String): WindowHandle? = open.find { window -> isMain(window) && keyOf(window) == key }

    private fun keyOf(window: WindowHandle): String? = controllerOf(window)?.key
}
