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

package com.davils.kide.engine.core.presentation.window.start.slot

import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectColumn
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectOrder
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsState
import com.davils.kide.engine.core.presentation.window.start.controller.project.sorted
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.project.ProjectsPage
import com.davils.kide.sdk.core.page.project.ProjectsPageState
import kotlinx.coroutines.flow.StateFlow
import com.davils.kide.sdk.core.page.project.ProjectColumn as SharedColumn
import com.davils.kide.sdk.core.page.project.RecentProject as SharedProject

internal class PluginProjectsPage(
    private val link: PageLink<ProjectsPageState>,
    private val access: PageAccess,
    private val controller: ProjectsController,
) : ProjectsPage {
    override val state: StateFlow<ProjectsPageState> get() = link.state

    override fun search(query: String) {
        change { controller.search(query) }
    }

    override fun sort(column: SharedColumn, isDescending: Boolean) {
        val order = ProjectOrder(column = ProjectColumn.valueOf(column.name), isDescending = isDescending)
        change { controller.arrange(order) }
    }

    override fun open(project: SharedProject) {
        change {
            val found = find(project)
            if (found?.isMissing == false) controller.open(found.path)
        }
    }

    override fun forget(project: SharedProject) {
        change { find(project)?.let(controller::forget) }
    }

    override fun create() {
        change { if (!controller.state.value.isBusy) controller.create() }
    }

    private fun find(project: SharedProject): RecentProject? {
        val listed = controller.state.value.recent.projects
        return listed.find { found -> found.path == project.path }
    }

    private fun change(action: () -> Unit) {
        link.change(access, action)
    }
}

internal fun sharedOf(state: ProjectsState): ProjectsPageState = ProjectsPageState(
    projects = state.order.sorted(state.recent.projects).map(::sharedOf),
    shown = state.shown.map(::sharedOf),
    query = state.query,
    column = SharedColumn.valueOf(state.order.column.name),
    isDescending = state.order.isDescending,
    isBusy = state.isBusy,
)

internal fun sharedOf(project: RecentProject): SharedProject = SharedProject(
    name = project.name,
    path = project.path,
    opened = project.opened,
    isMissing = project.isMissing,
)
