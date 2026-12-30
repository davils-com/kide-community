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
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.domain.usecase.project.CreateProject
import com.davils.kide.engine.core.domain.usecase.project.ForgetProject
import com.davils.kide.engine.core.domain.usecase.project.OpenProject
import com.davils.kide.engine.core.domain.usecase.project.PlanProject
import com.davils.kide.engine.core.domain.usecase.project.RefreshRecentProjects
import com.davils.kide.engine.core.domain.usecase.project.WatchProject
import com.davils.kide.engine.core.domain.usecase.project.WatchProjectKinds
import com.davils.kide.engine.core.domain.usecase.project.WatchRecentProjects
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectEntrance
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController

internal fun projectControllerOf(
    key: String,
    projects: ProjectRepository,
    onClose: () -> Unit = {},
): ProjectController = ProjectController(key = key, watchProject = WatchProject(projects), onClose = onClose)

internal fun projectsControllerOf(
    projects: ProjectRepository,
    recent: RecentProjectRepository,
    entrance: ProjectEntrance,
    onCreate: suspend () -> Unit,
): ProjectsController = ProjectsController(
    watchRecent = WatchRecentProjects(recent),
    openProject = OpenProject(projects = projects, recent = recent),
    forgetProject = ForgetProject(recent),
    refreshRecent = RefreshRecentProjects(recent),
    entrance = entrance,
    onCreate = onCreate,
)

internal fun newProjectControllerOf(
    projects: ProjectRepository,
    recent: RecentProjectRepository,
    entrance: ProjectEntrance,
    onLeave: suspend () -> Unit,
): NewProjectController = NewProjectController(
    watchRecent = WatchRecentProjects(recent),
    watchKinds = WatchProjectKinds(projects),
    planProject = PlanProject(projects),
    createProject = CreateProject(projects = projects, recent = recent),
    entrance = entrance,
    onLeave = onLeave,
)
