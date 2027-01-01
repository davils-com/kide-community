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

import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.source.project.ProjectWindowSource
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.ProjectProblem
import com.davils.kide.engine.core.domain.usecase.project.OpenProject
import com.davils.kide.engine.core.presentation.window.project.HomeRoute
import com.davils.kide.engine.core.presentation.window.start.NewProjectRoute
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val SINGLE: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal class EngineWindows(
    private val kinds: EngineKinds,
    private val router: WindowRouter,
    private val source: ProjectWindowSource,
    private val projects: ProjectRepository,
    private val openProject: OpenProject,
) {
    private val turn: Mutex = Mutex()

    private val entered: Channel<Unit> = Channel(Channel.CONFLATED)

    private val leaving: Channel<String> = Channel(Channel.UNLIMITED)

    private val open: List<WindowHandle> get() = router.windows.value

    suspend fun follow() {
        coroutineScope {
            launch { router.focused.collectLatest(::focus) }
            launch { entered.consumeEach { leaveStart() } }
            launch { leaving.consumeEach { key -> windowOf(key)?.let { window -> close(window) } } }
            router.windows.collect { release() }
        }
    }

    suspend fun showStart() {
        val _ = router.open(kinds.start)
    }

    suspend fun create() {
        showStart()
        val window = open.find { window -> window.kind == kinds.start } ?: return
        val _ = window.pages.navigate(NewProjectRoute, SINGLE)
    }

    suspend fun open(path: String) {
        if (enter { openProject(path) } != null) showStart()
    }

    suspend fun closeProjectOf(window: WindowHandle) {
        val key = keyOf(window) ?: return
        windowOf(key)?.let { found -> close(found) }
    }

    fun focusProject(key: String) {
        val _ = windowOf(key)?.let(router::focus)
    }

    suspend fun close(window: WindowHandle) {
        turn.withLock {
            val isOnly = open.count(kinds::isMain) == 1
            if (isOnly) showStart()
            val closed = router.close(window)
            if (isOnly && closed is WindowCloseResult.Refused) closeStart()
        }
    }

    fun leave(key: String) {
        val _ = leaving.trySend(key)
    }

    private suspend fun focus(window: WindowHandle?) {
        source.focus(window?.let(::keyOf))
        source.check()
    }

    suspend fun enter(find: suspend () -> Outcome<Project, ProjectProblem>): ProjectProblem? = turn.withLock {
        when (val found = find()) {
            is Outcome.Failure -> found.failure
            is Outcome.Success -> show(found.value.key)
        }
    }

    private suspend fun show(key: String): ProjectProblem? {
        val isShown = windowOf(key)?.let(router::focus) ?: isOpened(key)
        if (isShown) entered.send(Unit)
        return ProjectProblem.Failed.takeUnless { isShown }
    }

    private suspend fun isOpened(key: String): Boolean {
        val opened = router.open(kind = kinds.project, route = HomeRoute(key))
        if (!opened.isSuccess) projects.close(key)
        return opened.isSuccess
    }

    private suspend fun leaveStart() {
        turn.withLock { if (open.any { window -> keyOf(window) != null }) closeStart() }
    }

    private suspend fun closeStart() {
        val window = open.find { window -> window.kind == kinds.start } ?: return
        val _ = router.close(window)
    }

    private suspend fun release() {
        turn.withLock {
            val shown = open.mapNotNull(::keyOf)
            val known = projects.projects.current()
            val left = known.filterNot { project -> project.key in shown }
            left.forEach { project -> projects.close(project.key) }
        }
    }

    private fun windowOf(key: String): WindowHandle? =
        open.find { window -> kinds.isMain(window) && keyOf(window) == key }

    private fun keyOf(window: WindowHandle): String? = kinds.controllerOf(window)?.key
}
