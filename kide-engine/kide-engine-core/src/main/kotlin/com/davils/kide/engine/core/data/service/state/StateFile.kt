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

package com.davils.kide.engine.core.data.service.state

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kide.engine.core.data.service.project.ProjectHistory
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.configStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val MAX_BYTES: Long = 4_096

internal class StateFile<T>(
    private val definition: ConfigDefinition<T>,
    private val files: FileSystem,
    private val scope: CoroutineScope,
    private val maxBytes: Long = MAX_BYTES,
    formerIds: List<String> = emptyList(),
    private val onFault: (FileFaultRecord) -> Unit,
) {
    private val opener: StateOpener<T> = StateOpener(definition = definition, files = files, formerIds = formerIds)
    private val turn: Mutex = Mutex()
    private val told: MutableMap<Path, FileFault> = mutableMapOf()

    suspend fun read(place: StatePlace): StateOpening<T> = opening(place) { opening -> opening }

    suspend fun update(place: StatePlace, change: (T) -> T): Boolean = opening(place) { opening ->
        val isNewer = opening.fault == FileFault.Newer
        val result = opening.config.takeUnless { isNewer }?.update(transform = change)
        isNewer || result?.isSaved == true
    }

    suspend fun refuse(place: StatePlace): Boolean = turn.withLock {
        val fault = FileFault.Refused.takeIf { opener.isRefused(place.root) } ?: FileFault.Unread
        tell(place = place, fault = fault)
        fault == FileFault.Refused
    }

    private suspend fun <R> opening(place: StatePlace, block: suspend (StateOpening<T>) -> R): R = turn.withLock {
        val store = configStore(scope) {
            history { isEnabled = false }
            inFiles(fileSystem = files, root = place.root, state = place.work)
            isWatching = false
            maxResourceSize = maxBytes
        }
        try {
            val lost = StateOpening<T>(config = null, fault = FileFault.Unread)
            val opening = lost.takeUnless { opener.isTakenOver(place) } ?: opener.open(store = store, root = place.root)
            tell(place = place, fault = opening.fault)
            block(opening)
        } finally {
            withContext(NonCancellable) {
                store.close()
                val history: Path = place.work.child(definition.id)
                ProjectHistory(files = files, place = history).forget()
            }
        }
    }

    private fun tell(place: StatePlace, fault: FileFault?) {
        val file = opener.placeIn(place.root)
        val before = told.remove(file)
        if (fault == null) return
        told[file] = fault
        if (fault != before) onFault(FileFaultRecord(file = "$file", fault = fault))
    }
}
