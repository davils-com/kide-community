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

import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.domain.model.project.ProjectProblem
import com.davils.kiro.application.core.data.ToDomainMapper

internal class ProjectProblemMapper : ToDomainMapper<ProjectFault, ProjectProblem> {
    override fun toDomain(dto: ProjectFault): ProjectProblem = when (dto) {
        ProjectFault.NoName -> ProjectProblem.NoName
        ProjectFault.BadName -> ProjectProblem.BadName
        ProjectFault.BadLocation -> ProjectProblem.BadLocation
        ProjectFault.Occupied -> ProjectProblem.Occupied
        ProjectFault.NotWritable -> ProjectProblem.NotWritable
        ProjectFault.Missing -> ProjectProblem.Missing
        ProjectFault.Unreadable -> ProjectProblem.Unreadable
        ProjectFault.TooNew -> ProjectProblem.TooNew
        ProjectFault.TemplateFailed -> ProjectProblem.TemplateFailed
        ProjectFault.Failed -> ProjectProblem.Failed
    }
}
