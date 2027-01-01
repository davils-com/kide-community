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

package com.davils.kide.sdk.testing.internal

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.extension.Extensions
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kide.sdk.core.state.StateDefinition
import com.davils.kide.sdk.core.state.StateFiles
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigResult
import com.davils.konfig.store.Opening
import com.davils.konfig.store.configStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private fun <T> Config<T>.current(): T = value.value

internal class TestStates(
    private val files: FileSystem,
    private val scope: CoroutineScope,
    val definitions: Extensions<StateDefinition>,
) : StateFiles {
    private val turn: Mutex = Mutex()

    override fun <T> of(plugin: AddonId, definition: ConfigDefinition<T>): ProjectState<T> = object : ProjectState<T> {
        override suspend fun read(project: Project): T? =
            opened(place = placeOf(plugin, project), definition = definition) { config -> config?.current() }

        override suspend fun update(project: Project, change: (T) -> T): Boolean =
            opened(place = placeOf(plugin, project), definition = definition) { config ->
                val result = config?.update(transform = change)
                result is ConfigResult.Applied || result == ConfigResult.Unchanged
            }
    }

    private fun placeOf(plugin: AddonId, project: Project): Path =
        Path.parse("state://projects/${project.root.scheme}/plugins/$plugin")

    private suspend fun <T, R> opened(
        place: Path,
        definition: ConfigDefinition<T>,
        block: suspend (Config<T>?) -> R,
    ): R = turn.withLock {
        val store = configStore(scope) {
            history { isEnabled = false }
            inFiles(fileSystem = files, root = place, state = place)
            isWatching = false
        }
        try {
            val opening = store.open(definition)
            block((opening as? Opening.Opened)?.config)
        } finally {
            withContext(NonCancellable) { store.close() }
        }
    }
}
