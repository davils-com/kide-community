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

package com.davils.kide.engine.core.data.source.project

import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.dto.project.NewProjectRecord
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.data.dto.project.ProjectPlanRecord
import com.davils.kide.engine.core.data.dto.project.ProjectRecord
import com.davils.kide.engine.core.data.dto.project.TemplateRecord
import com.davils.kiro.application.core.data.DataSource
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kore.core.outcome.Outcome

internal interface ProjectSource : DataSource {
    val records: LiveValue<List<ProjectRecord>>

    val templates: LiveValue<List<TemplateRecord>>

    suspend fun plan(project: NewProjectRecord): ProjectPlanRecord

    suspend fun create(project: NewProjectRecord): Outcome<ProjectRecord, ProjectFault>

    suspend fun open(path: String): Outcome<ProjectRecord, ProjectFault>

    suspend fun close(key: String)

    suspend fun keepMenu(key: String, menu: MenuShapeRecord)
}
