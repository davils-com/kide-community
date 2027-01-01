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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.core.FileSystem
import com.davils.kide.engine.core.data.service.project.ProjectStates
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.data.service.state.StateFile
import com.davils.kide.engine.core.data.service.state.StatePlace
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kide.sdk.core.state.StateFiles
import com.davils.konfig.core.ConfigDefinition
import kotlinx.coroutines.CoroutineScope

private const val FOLDER: String = "plugins"
private const val MAX_BYTES: Long = 262_144

internal class PluginStates(
    private val files: FileSystem,
    private val scope: CoroutineScope,
    private val faults: StateFaults,
) : StateFiles {
    private val states: ProjectStates = ProjectStates(files)

    override fun <T> of(plugin: AddonId, definition: ConfigDefinition<T>): ProjectState<T> {
        val file = StateFile(
            definition = definition,
            files = files,
            scope = scope,
            maxBytes = MAX_BYTES,
            onFault = faults::tell,
        )
        return object : ProjectState<T> {
            override suspend fun read(project: Project): T? {
                val opening = file.read(placeOf(plugin, project))
                return opening.value
            }

            override suspend fun update(project: Project, change: (T) -> T): Boolean =
                file.update(place = placeOf(plugin, project), change = change)
        }
    }

    private fun placeOf(plugin: AddonId, project: Project): StatePlace {
        val own = states.placeOf(project)
        return StatePlace(own.child(FOLDER).child("$plugin"))
    }
}
