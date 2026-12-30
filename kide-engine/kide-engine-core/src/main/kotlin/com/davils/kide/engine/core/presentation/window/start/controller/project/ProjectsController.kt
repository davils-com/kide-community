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

package com.davils.kide.engine.core.presentation.window.start.controller.project

import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.domain.usecase.project.ForgetProject
import com.davils.kide.engine.core.domain.usecase.project.OpenProject
import com.davils.kide.engine.core.domain.usecase.project.RefreshRecentProjects
import com.davils.kide.engine.core.domain.usecase.project.WatchRecentProjects
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke

internal class ProjectsController(
    private val watchRecent: WatchRecentProjects,
    private val openProject: OpenProject,
    private val forgetProject: ForgetProject,
    private val refreshRecent: RefreshRecentProjects,
    private val entrance: ProjectEntrance,
    private val onCreate: suspend () -> Unit,
) : StatefulController<ProjectsState>(initial = ProjectsState(watchRecent().current())) {
    override suspend fun onStart() {
        observe(watchRecent().changes) { state, recent -> state.copy(recent = recent) }
        refresh()
    }

    fun refresh() {
        launch { refreshRecent() }
    }

    fun search(query: String) {
        update { state -> state.copy(query = query) }
    }

    fun sort(column: ProjectColumn) {
        update { state -> state.copy(order = state.order.by(column)) }
    }

    fun arrange(order: ProjectOrder) {
        update { state -> state.copy(order = order) }
    }

    fun open(path: String) {
        val isBegun = updateIf({ state -> !state.isBusy }) { state ->
            state.copy(isBusy = true, problem = null, typed = null)
        }
        if (isBegun) launch { enter(path) }
    }

    fun type(path: String) {
        update { state -> state.copy(typed = path) }
    }

    fun dismiss() {
        update { state -> state.copy(typed = null) }
    }

    fun forget(project: RecentProject) {
        launch { forgetProject(project.path) }
    }

    fun create() {
        launch { onCreate() }
    }

    private suspend fun enter(path: String) {
        try {
            val problem = entrance.enter { openProject(path) }
            update { state -> state.copy(problem = problem) }
        } finally {
            update { state -> state.copy(isBusy = false) }
        }
        refreshRecent()
    }
}
