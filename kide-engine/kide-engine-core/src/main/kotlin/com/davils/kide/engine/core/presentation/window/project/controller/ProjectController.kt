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

package com.davils.kide.engine.core.presentation.window.project.controller

import androidx.compose.runtime.key
import com.davils.kide.engine.core.domain.usecase.project.WatchProject
import com.davils.kiro.application.core.controller.StatefulController

internal class ProjectController(
    val key: String,
    private val watchProject: WatchProject,
    private val onClose: () -> Unit,
) : StatefulController<ProjectState>(initial = ProjectState(watchProject(key).current())) {
    override suspend fun onStart() {
        observe(watchProject(key).changes) { state, project -> state.copy(project = project ?: state.project) }
    }

    fun close() {
        onClose()
    }
}
