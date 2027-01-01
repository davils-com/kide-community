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

package com.davils.kide.sdk.core.state.internal

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Dependency
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kide.sdk.core.state.StateFiles
import com.davils.konfig.core.ConfigDefinition

internal class OfferedState<T>(
    private val plugin: AddonId,
    private val definition: ConfigDefinition<T>,
    private val files: Dependency<StateFiles>,
) : ProjectState<T> {
    private val kept: ProjectState<T> by lazy {
        val offered = files.get()
        offered.of(plugin = plugin, definition = definition)
    }

    override suspend fun read(project: Project): T? = kept.read(project)

    override suspend fun update(project: Project, change: (T) -> T): Boolean = kept.update(project, change)

    override fun toString(): String = "ProjectState(${definition.id})"
}
