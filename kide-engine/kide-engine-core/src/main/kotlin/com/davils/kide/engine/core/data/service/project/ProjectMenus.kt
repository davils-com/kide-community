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
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.store.Config
import com.davils.konfig.store.OnCorrupt
import com.davils.konfig.store.Opening
import com.davils.konfig.store.configStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

private const val ID: String = "menu"
private const val MAX_BYTES: Long = 4_096
private val definition: ConfigDefinition<MenuShapeRecord> = configuration(id = ID)

internal class ProjectMenus(private val files: FileSystem, private val scope: CoroutineScope) {
    private val states: ProjectStates = ProjectStates(files)

    suspend fun read(key: String): MenuShapeRecord =
        opening(key) { config -> config?.run { value.value } } ?: MenuShapeRecord()

    suspend fun write(key: String, menu: MenuShapeRecord): Boolean = opening(key) { config ->
        val result = config?.update { menu }
        result?.isSaved == true
    }

    private suspend fun <R> opening(key: String, block: suspend (Config<MenuShapeRecord>?) -> R): R {
        val place = states.placeOf(key)
        val store = configStore(scope) {
            history { isEnabled = false }
            inFiles(fileSystem = files, root = place, state = place)
            isWatching = false
            maxResourceSize = MAX_BYTES
        }
        try {
            val opening = store.open(definition) { onCorrupt = OnCorrupt.Quarantine }
            return block((opening as? Opening.Opened)?.config)
        } finally {
            withContext(NonCancellable) {
                store.close()
                ProjectHistory(files = files, place = place.child(ID)).forget()
            }
        }
    }
}
