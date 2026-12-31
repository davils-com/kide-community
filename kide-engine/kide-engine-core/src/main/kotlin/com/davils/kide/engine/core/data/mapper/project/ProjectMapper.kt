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

package com.davils.kide.engine.core.data.mapper.project

import com.davils.kide.engine.core.data.dto.project.ProjectRecord
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kiro.application.core.data.ToDomainMapper

internal class ProjectMapper(
    private val layouts: LayoutProblemMapper = LayoutProblemMapper(),
    private val menus: MenuShapeMapper = MenuShapeMapper(),
) : ToDomainMapper<ProjectRecord, Project> {
    override fun toDomain(dto: ProjectRecord): Project = Project(
        key = dto.key,
        name = dto.name,
        path = dto.path,
        root = dto.root,
        menu = menus.toDomain(dto.menu),
        isMissing = dto.isMissing,
        layoutProblem = dto.layoutFault?.let(layouts::toDomain),
    )
}
