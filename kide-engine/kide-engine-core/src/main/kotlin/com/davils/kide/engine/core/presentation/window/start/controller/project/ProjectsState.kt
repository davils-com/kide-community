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

import com.davils.kide.engine.core.domain.model.project.ProjectProblem
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.domain.model.project.RecentProjects
import com.davils.kiro.application.core.controller.ControllerState

private fun RecentProject.matches(query: String): Boolean =
    name.contains(query, ignoreCase = true) || place.contains(query, ignoreCase = true)

internal data class ProjectsState(
    val recent: RecentProjects,
    val query: String = "",
    val order: ProjectOrder = ProjectOrder(),
    val typed: String? = null,
    val problem: ProjectProblem? = null,
    val isBusy: Boolean = false,
) : ControllerState {
    val shown: List<RecentProject> =
        order.sorted(recent.projects.filter { project -> project.matches(query.trim()) })
}
