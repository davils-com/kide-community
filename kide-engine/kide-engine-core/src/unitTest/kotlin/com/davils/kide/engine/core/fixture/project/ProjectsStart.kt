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

package com.davils.kide.engine.core.fixture.project

import com.davils.kide.engine.core.data.dto.project.RecentProjectRecord
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.mock.project.RecentProjectMock
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.fixture.controller.projectsControllerOf
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kore.core.outcome.failureOrNull
import java.util.concurrent.atomic.AtomicInteger

internal class ProjectsStart(projects: List<RecentProjectRecord> = emptyList(), missing: Set<String> = emptySet()) {
    val source: ProjectMock = ProjectMock()
    val recent: RecentProjectMock = RecentProjectMock(projects = projects, missing = missing)
    val created: AtomicInteger = AtomicInteger()
    val controller: ProjectsController = projectsControllerOf(
        projects = ProjectRepository(source),
        recent = RecentProjectRepository(recent),
        entrance = { find -> find().failureOrNull() },
        onCreate = { val _ = created.incrementAndGet() },
    )

    fun opened(): List<String> {
        val open = source.records.current()
        return open.map { project -> project.path }
    }
}
