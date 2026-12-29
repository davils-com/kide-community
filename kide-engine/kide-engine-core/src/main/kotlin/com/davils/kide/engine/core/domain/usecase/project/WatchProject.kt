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

package com.davils.kide.engine.core.domain.usecase.project

import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.WatchUseCase
import com.davils.kiro.application.core.domain.map

internal class WatchProject(private val repository: ProjectRepository) : WatchUseCase<String, Project?> {
    override fun invoke(input: String): LiveValue<Project?> =
        repository.projects.map { projects -> projects.find { project -> project.key == input } }
}
