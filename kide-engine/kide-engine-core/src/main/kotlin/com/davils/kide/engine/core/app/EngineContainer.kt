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

package com.davils.kide.engine.core.app

import com.davils.kide.engine.core.app.module.Scopes
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kontext.core.Container
import com.davils.kontext.core.Scope
import com.davils.kontext.core.ScopeId
import com.davils.kontext.core.ScopeKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

private fun mainOf(window: WindowHandle): WindowId {
    val main = window.parent.takeIf { window.part != null }
    return main ?: window.id
}

private fun EntryContext<*>.shown(): WindowHandle = checkNotNull(window) { "The page is in no window" }

internal class EngineContainer {
    private val opened: MutableStateFlow<Container?> = MutableStateFlow(null)

    private val scopes: ConcurrentHashMap<ScopeId, Scope> = ConcurrentHashMap()

    val current: Container get() = checkNotNull(opened.value) { "The engine has not started yet" }

    fun open(container: Container) {
        opened.value = container
    }

    inline fun <reified T : Any> get(): T = current.get()

    fun startOf(page: EntryContext<*>): Scope = scopeOf(window = page.shown(), key = Scopes.Start)

    fun projectOf(page: EntryContext<*>, project: ProjectKey): Scope = projectOf(page.shown(), project)

    fun projectOf(window: WindowHandle, project: ProjectKey): Scope =
        scopeOf(window = window, key = Scopes.Project, project = project)

    fun settingsOf(page: EntryContext<*>): Scope = settingsOf(page.shown())

    fun settingsOf(window: WindowHandle): Scope = scopeOf(window = window, key = Scopes.Settings)

    override fun toString(): String = "EngineContainer(scopes=${scopes.size})"

    private fun scopeOf(window: WindowHandle, key: ScopeKey, project: ProjectKey? = null): Scope {
        val id = ScopeId("${key.value}:${mainOf(window).value}")
        return scopes.computeIfAbsent(id) { _ -> opened(id = id, key = key, window = window, project = project) }
    }

    private fun opened(id: ScopeId, key: ScopeKey, window: WindowHandle, project: ProjectKey?): Scope {
        val container = current
        val scope = container.openScope(key = key, id = id) {
            provide<WindowHandle>(window)
            project?.let { found -> provide(found) }
        }
        val _ = container.coroutineScope.launch {
            val _ = window.state.first { state -> state == WindowState.Closed }
            val _ = scopes.remove(id)
            val _ = scope.close()
        }
        return scope
    }
}
