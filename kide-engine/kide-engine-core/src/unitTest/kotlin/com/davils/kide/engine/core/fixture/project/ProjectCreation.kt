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

import com.davils.kide.engine.core.data.dto.project.NewProjectRecord
import com.davils.kide.engine.core.data.dto.project.TemplateRecord
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.mock.project.RecentProjectMock
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.fixture.controller.newProjectControllerOf
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kore.core.outcome.failureOrNull
import java.util.concurrent.atomic.AtomicInteger

internal class ProjectCreation(templates: List<TemplateRecord> = emptyList()) {
    val source: ProjectMock = ProjectMock(templates)
    val left: AtomicInteger = AtomicInteger()
    val controller: NewProjectController = newProjectControllerOf(
        projects = ProjectRepository(source),
        recent = RecentProjectRepository(RecentProjectMock()),
        entrance = { find -> find().failureOrNull() },
        onLeave = { val _ = left.incrementAndGet() },
    )

    fun created(): List<NewProjectRecord> = source.created.value

    fun isOpen(): Boolean {
        val open = source.records.current()
        return open.size == 1
    }
}
