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

package com.davils.kide.engine.core.data.mock.project

import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.dto.project.NewProjectRecord
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.data.dto.project.ProjectPlanRecord
import com.davils.kide.engine.core.data.dto.project.ProjectRecord
import com.davils.kide.engine.core.data.dto.project.TemplateRecord
import com.davils.kide.engine.core.data.source.project.ProjectSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class ProjectMock(templates: List<TemplateRecord> = emptyList()) : ProjectSource, Mock {
    private val kept: MutableStateFlow<List<ProjectRecord>> = MutableStateFlow(emptyList())
    val offered: MutableStateFlow<List<TemplateRecord>> = MutableStateFlow(templates)
    val created: MutableStateFlow<List<NewProjectRecord>> = MutableStateFlow(emptyList())
    var fault: ProjectFault? = null

    override val records: LiveValue<List<ProjectRecord>> = kept.asLiveValue()

    override val templates: LiveValue<List<TemplateRecord>> = offered.asLiveValue()

    override suspend fun plan(project: NewProjectRecord): ProjectPlanRecord {
        val unnamed = ProjectFault.NoName.takeIf { project.name.isBlank() }
        return ProjectPlanRecord(path = pathOf(project).takeIf { unnamed == null }, fault = unnamed ?: fault)
    }

    override suspend fun create(project: NewProjectRecord): Outcome<ProjectRecord, ProjectFault> {
        created.update { known -> known + project }
        return open(pathOf(project))
    }

    override suspend fun open(path: String): Outcome<ProjectRecord, ProjectFault> {
        fault?.let { found -> return Outcome.Failure(found) }
        val name = path.substringAfterLast('/')
        val key = path.hashCode().toHexString()
        val new = ProjectRecord(key = key, name = name, path = path, root = Path.parse("project-$key://"))
        val record = kept.value.find { known -> known.key == key } ?: new
        kept.update { known -> known.filterNot { found -> found.key == key } + record }
        return Outcome.Success(record)
    }

    override suspend fun close(key: String) {
        kept.update { known -> known.filterNot { record -> record.key == key } }
    }

    override suspend fun keepMenu(key: String, menu: MenuShapeRecord) {
        kept.update { known ->
            known.map { record -> record.takeUnless { found -> found.key == key } ?: record.copy(menu = menu) }
        }
    }

    fun lose(isMissing: Boolean) {
        kept.update { known -> known.map { record -> record.copy(isMissing = isMissing) } }
    }

    fun spoil(fault: LayoutFault?) {
        kept.update { known -> known.map { record -> record.copy(layoutFault = fault) } }
    }

    private fun pathOf(project: NewProjectRecord): String = "${project.location}/${project.name}"
}
