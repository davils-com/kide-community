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

package com.davils.kide.engine.core.data.service.project

import com.davils.katalog.core.FileSystem
import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.data.service.state.StateFile
import com.davils.kide.engine.core.data.service.state.StatePlace
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import kotlinx.coroutines.CoroutineScope

internal val menuConfiguration: ConfigDefinition<MenuShapeRecord> = configuration(id = "menu")

internal class ProjectMenus(files: FileSystem, scope: CoroutineScope, faults: StateFaults) {
    private val states: ProjectStates = ProjectStates(files)
    private val kept: StateFile<MenuShapeRecord> =
        StateFile(definition = menuConfiguration, files = files, scope = scope, onFault = faults::tell)

    suspend fun read(key: String): MenuShapeRecord {
        val opening = kept.read(placeOf(key))
        return opening.value ?: MenuShapeRecord()
    }

    suspend fun write(key: String, menu: MenuShapeRecord): Boolean = kept.update(placeOf(key)) { menu }

    private fun placeOf(key: String): StatePlace = StatePlace(states.placeOf(key))
}
