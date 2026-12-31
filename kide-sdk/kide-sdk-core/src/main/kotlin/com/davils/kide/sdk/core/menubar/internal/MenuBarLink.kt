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

package com.davils.kide.sdk.core.menubar.internal

import com.davils.kide.sdk.core.menubar.MenuBarWindow
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

private val NO_PROJECT: LiveValue<Project?> = MutableStateFlow(null).asLiveValue()

internal class MenuBarLink<S : Any>(
    private val plugin: String,
    private val state: StateFlow<S?>,
    private val windows: () -> WindowRouter,
    private val projects: () -> Projects,
    private val onFailure: (title: Message) -> Unit,
    private val follow: (id: String, find: (state: S) -> Flow<Badge?>) -> StateFlow<Badge?>,
) {
    fun idOf(id: String): String = "$plugin.$id"

    fun badgeOf(id: String, find: (state: S) -> Flow<Badge?>): StateFlow<Badge?> = follow(id, find)

    fun enabledIn(
        window: WindowHandle,
        needsProject: Boolean = true,
        find: (MenuBarWindow.(state: S) -> Flow<Boolean>)? = null,
    ): LiveValue<Boolean> = WindowValue(state = state, initial = false) { found ->
        val shown = projects().of(window)
        val allowed = find?.invoke(shownIn(window), found) ?: flowOf(true)
        combine(shown.changes, allowed) { project, isAllowed -> isAllowed && (project != null || !needsProject) }
    }

    fun <T> valueIn(window: WindowHandle, initial: T, find: MenuBarWindow.(state: S) -> Flow<T>): LiveValue<T> =
        WindowValue(state = state, initial = initial) { found -> shownIn(window).find(found) }

    suspend fun run(title: Message, pages: PageRouter, block: suspend MenuBarWindow.(state: S) -> Unit) {
        val found = state.value ?: return
        val window = MenuBarWindow(pages = pages, shown = projectOf(pages))
        val result = attempted { window.block(found) }
        result.onFailure { onFailure(title) }
        result.getOrThrow()
    }

    override fun toString(): String = "MenuBarLink($plugin)"

    private fun shownIn(window: WindowHandle): MenuBarWindow =
        MenuBarWindow(pages = window.pages, shown = projects().of(window))

    private fun projectOf(pages: PageRouter): LiveValue<Project?> {
        val open = windows().windows.value
        val window = open.find { found -> found.pages === pages }
        return window?.let(projects()::of) ?: NO_PROJECT
    }
}
