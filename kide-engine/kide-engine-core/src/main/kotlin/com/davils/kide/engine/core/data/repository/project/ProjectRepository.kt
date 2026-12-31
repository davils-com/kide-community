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

package com.davils.kide.engine.core.data.repository.project

import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.data.dto.project.ProjectRecord
import com.davils.kide.engine.core.data.mapper.project.MenuShapeMapper
import com.davils.kide.engine.core.data.mapper.project.NewProjectMapper
import com.davils.kide.engine.core.data.mapper.project.ProjectKindMapper
import com.davils.kide.engine.core.data.mapper.project.ProjectMapper
import com.davils.kide.engine.core.data.mapper.project.ProjectPlanMapper
import com.davils.kide.engine.core.data.mapper.project.ProjectProblemMapper
import com.davils.kide.engine.core.data.source.project.ProjectSource
import com.davils.kide.engine.core.domain.model.project.MenuShape
import com.davils.kide.engine.core.domain.model.project.NewProject
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.ProjectKind
import com.davils.kide.engine.core.domain.model.project.ProjectPlan
import com.davils.kide.engine.core.domain.model.project.ProjectProblem
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.kore.core.outcome.Outcome

internal class ProjectRepository(
    source: ProjectSource,
    private val mapper: ProjectMapper = ProjectMapper(),
    private val plans: ProjectPlanMapper = ProjectPlanMapper(),
    private val problems: ProjectProblemMapper = ProjectProblemMapper(),
    private val drafts: NewProjectMapper = NewProjectMapper(),
    private val menus: MenuShapeMapper = MenuShapeMapper(),
    kinds: ProjectKindMapper = ProjectKindMapper(),
) : Repository<ProjectSource>(source) {
    val projects: LiveValue<List<Project>> = source.records.map(mapper::toDomainList)

    val kinds: LiveValue<List<ProjectKind>> = source.templates.map(kinds::toDomainList)

    suspend fun plan(project: NewProject): ProjectPlan = plans.toDomain(source.plan(drafts.toDto(project)))

    suspend fun create(project: NewProject): Outcome<Project, ProjectProblem> =
        resultOf(source.create(drafts.toDto(project)))

    suspend fun open(path: String): Outcome<Project, ProjectProblem> = resultOf(source.open(path))

    suspend fun close(key: String) {
        source.close(key)
    }

    suspend fun keepMenu(key: String, menu: MenuShape) {
        source.keepMenu(key = key, menu = menus.toDto(menu))
    }

    private fun resultOf(result: Outcome<ProjectRecord, ProjectFault>): Outcome<Project, ProjectProblem> =
        when (result) {
            is Outcome.Success -> Outcome.Success(mapper.toDomain(result.value))
            is Outcome.Failure -> Outcome.Failure(problems.toDomain(result.failure))
        }
}
