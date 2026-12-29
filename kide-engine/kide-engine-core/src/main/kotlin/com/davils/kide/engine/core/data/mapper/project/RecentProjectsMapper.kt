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

import com.davils.kide.engine.core.data.dto.project.ShelfRecord
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.domain.model.project.RecentProjects
import com.davils.kiro.application.core.data.ToDomainMapper

private const val HOME: String = "~"

internal class RecentProjectsMapper : ToDomainMapper<ShelfRecord, RecentProjects> {
    override fun toDomain(dto: ShelfRecord): RecentProjects = RecentProjects(
        location = placeOf(path = dto.location, home = dto.home),
        projects = dto.projects.map { project ->
            RecentProject(
                path = project.path,
                place = placeOf(path = project.path, home = dto.home),
                name = project.name,
                opened = project.opened,
                isMissing = project.path in dto.missing,
            )
        },
    )

    private fun placeOf(path: String, home: String): String {
        val rest = path.removePrefix(home)
        val isBelow = path.startsWith(home) && (rest.startsWith('/') || rest.startsWith('\\'))
        return "$HOME$rest".takeIf { isBelow } ?: path
    }
}
