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

package com.davils.kide.engine.core.data.service.window

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.data.dto.window.WindowSizeRecord
import com.davils.kide.engine.core.data.dto.window.WindowSizesRecord
import com.davils.kide.engine.core.data.service.project.ProjectStates
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.data.service.state.StateFile
import com.davils.kide.engine.core.data.service.state.StatePlace
import com.davils.kiro.application.addon.navigation.window.WindowStore
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import kotlinx.coroutines.CoroutineScope

internal val windowConfiguration: ConfigDefinition<WindowSizeRecord> = configuration(id = "window")
internal val windowsConfiguration: ConfigDefinition<WindowSizesRecord> = configuration(id = "windows")

internal class WindowSizes(files: FileSystem, scope: CoroutineScope, faults: StateFaults) {
    private val states: ProjectStates = ProjectStates(files)
    private val shared: StateFile<WindowSizesRecord> =
        StateFile(definition = windowsConfiguration, files = files, scope = scope, onFault = faults::tell)
    private val own: StateFile<WindowSizeRecord> =
        StateFile(definition = windowConfiguration, files = files, scope = scope, onFault = faults::tell)
    private val common: StatePlace = StatePlace(root = Path.parse("state://"), work = states.recent)

    val start: WindowStore = SizeStore(
        read = { shared.read(common).value?.start },
        write = { size -> shared.update(common) { sizes -> sizes.copy(start = size) } },
    )

    fun of(project: String): WindowStore {
        val place = StatePlace(states.placeOf(project))
        return SizeStore(
            read = {
                val size = own.read(place).value?.takeIf { found -> found.width != null }
                size ?: shared.read(common).value?.project
            },
            write = { size ->
                val isShared = shared.update(common) { sizes -> sizes.copy(project = size) }
                own.update(place) { size } && isShared
            },
        )
    }
}
