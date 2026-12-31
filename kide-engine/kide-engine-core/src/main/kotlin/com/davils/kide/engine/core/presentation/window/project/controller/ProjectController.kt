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

package com.davils.kide.engine.core.presentation.window.project.controller

import com.davils.kide.engine.core.domain.model.notice.ShownNotice
import com.davils.kide.engine.core.domain.model.project.MenuChange
import com.davils.kide.engine.core.domain.usecase.WatchHeadings
import com.davils.kide.engine.core.domain.usecase.notice.ClearNotices
import com.davils.kide.engine.core.domain.usecase.notice.ReadNotices
import com.davils.kide.engine.core.domain.usecase.notice.RemoveNotice
import com.davils.kide.engine.core.domain.usecase.notice.WatchNotices
import com.davils.kide.engine.core.domain.usecase.project.KeepMenu
import com.davils.kide.engine.core.domain.usecase.project.WatchProject
import com.davils.kide.engine.core.domain.usecase.project.WatchRecentProjects
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private fun ProjectState.turned(isOpen: Boolean): ProjectState =
    copy(menu = menu.copy(isOpen = isOpen).takeIf { isWide } ?: menu, isMenuOpen = isOpen)

internal class ProjectController(
    val key: String,
    private val watchProject: WatchProject,
    private val keepMenu: KeepMenu,
    private val watchNotices: WatchNotices,
    private val readNotices: ReadNotices,
    private val removeNotice: RemoveNotice,
    private val clearNotices: ClearNotices,
    private val watchHeadings: WatchHeadings,
    private val watchRecent: WatchRecentProjects,
    private val links: ProjectLinks,
) : StatefulController<ProjectState>(initial = ProjectState(watchProject(key).current())) {
    override suspend fun onStart() {
        observe(watchProject(key).changes) { state, project -> state.copy(project = project ?: state.project) }
        observe(watchNotices().changes) { state, notices -> state.copy(notices = notices) }
        observe(watchHeadings().changes) { state, headings -> state.copy(headings = headings) }
        observe(watchRecent().changes) { state, recent -> state.copy(recent = recent.projects) }
        val menus = state.map { state -> state.menu }.distinctUntilChanged()
        launch { menus.collect { menu -> keepMenu(MenuChange(project = key, menu = menu)) } }
    }

    fun toggleMenu() {
        update { state -> state.turned(isOpen = !state.isMenuOpen) }
    }

    fun fit(isWide: Boolean) {
        val _ = updateIf({ state -> state.isWide != isWide }) { state ->
            state.copy(isWide = isWide, isMenuOpen = isWide && state.menu.isOpen)
        }
    }

    fun openMenu(isOpen: Boolean) {
        val _ = updateIf({ state -> state.isMenuOpen != isOpen }) { state -> state.turned(isOpen) }
    }

    fun resizeMenu(width: Int?) {
        update { state -> state.copy(menu = state.menu.copy(width = width)) }
    }

    fun showPalette(isShown: Boolean) {
        update { state -> state.copy(isPaletteShown = isShown) }
    }

    fun readNotices() {
        launch { readNotices.invoke() }
    }

    fun open(notice: ShownNotice) {
        notice.route?.let { route -> launch { links.onOpen(route) } }
    }

    fun remove(notice: ShownNotice) {
        launch { removeNotice(notice.id) }
    }

    fun clearNotices() {
        launch { clearNotices.invoke() }
    }

    fun openSettings(route: Route) {
        launch { links.onSettings(route) }
    }

    fun openProject(path: String) {
        launch { links.onProject(path) }
    }

    fun close() {
        links.onClose()
    }
}
