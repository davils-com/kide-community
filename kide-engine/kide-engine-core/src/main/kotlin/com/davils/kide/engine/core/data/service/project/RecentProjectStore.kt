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
import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.data.dto.project.RecentProjectsRecord
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.store.Config
import com.davils.konfig.store.OnCorrupt
import com.davils.konfig.store.Opening
import com.davils.konfig.store.configStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val ID: String = "projects"
private val definition: ConfigDefinition<RecentProjectsRecord> = configuration(id = ID)
private val ROOT: Path = Path.parse("state://")

internal class RecentProjectStore private constructor(
    private val config: Config<RecentProjectsRecord>?,
    private val history: ProjectHistory,
) {
    val isKept: Boolean get() = config != null

    private val turn: Mutex = Mutex()
    private val unkept: MutableStateFlow<RecentProjectsRecord> = MutableStateFlow(RecentProjectsRecord())

    val value: LiveValue<RecentProjectsRecord> = (config?.value ?: unkept).asLiveValue()

    suspend fun update(change: (RecentProjectsRecord) -> RecentProjectsRecord) {
        if (config == null) return unkept.update(change)
        turn.withLock {
            val _ = config.update(transform = change)
            history.forget()
        }
    }

    companion object {
        suspend fun opened(files: FileSystem, scope: CoroutineScope, log: ProjectLog): RecentProjectStore {
            val recent = ProjectStates(files).recent
            val store = configStore(scope) {
                history { isEnabled = false }
                inFiles(fileSystem = files, root = ROOT, state = recent)
            }
            val opening = store.open(definition) { onCorrupt = OnCorrupt.Quarantine }
            val config = (opening as? Opening.Opened)?.config
            if (config == null) log.unlisted("$opening")
            val history = ProjectHistory(files = files, place = recent.child(ID))
            if (config != null) history.forget()
            return RecentProjectStore(config = config, history = history)
        }
    }
}
