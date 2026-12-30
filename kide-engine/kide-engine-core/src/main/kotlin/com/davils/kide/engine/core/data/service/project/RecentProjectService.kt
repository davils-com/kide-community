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

import com.davils.kide.engine.core.data.dto.project.RecentProjectRecord
import com.davils.kide.engine.core.data.dto.project.RecentProjectsRecord
import com.davils.kide.engine.core.data.dto.project.ShelfRecord
import com.davils.kide.engine.core.data.source.project.RecentProjectSource
import com.davils.kide.engine.core.infrastructure.directoryOf
import com.davils.kide.engine.core.infrastructure.homeDirectory
import com.davils.kide.engine.core.infrastructure.stableKey
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.nio.file.Path
import kotlin.io.path.isDirectory
import kotlin.time.Clock

private const val MAX_PROJECTS: Int = 50
private const val DEFAULT_LOCATION: String = "Projects"

internal class RecentProjectService(
    private val store: RecentProjectStore,
    private val states: ProjectStates,
    private val clock: Clock = Clock.System,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : RecentProjectSource,
    Service {
    private val missing: MutableStateFlow<Set<String>> = MutableStateFlow(emptySet())
    private val home: Path = homeDirectory

    override val records: LiveValue<ShelfRecord> =
        liveValueOf(changes = combine(store.value.changes, missing, ::recordOf)) {
            recordOf(kept = store.value.current(), missing = missing.value)
        }

    override suspend fun put(path: String, name: String) {
        val project = RecentProjectRecord(path = path, name = name, opened = clock.now())
        missing.update { known -> known - path }
        store.update { record ->
            val others = record.projects.filterNot { known -> known.path == path }
            record.copy(projects = (listOf(project) + others).take(MAX_PROJECTS))
        }
    }

    override suspend fun remove(path: String) {
        store.update { record -> record.copy(projects = record.projects.filterNot { known -> known.path == path }) }
        keyOf(path)?.let { key -> states.drop(key) }
    }

    override suspend fun settle(location: String) {
        val place = directoryOf(location) ?: return
        store.update { record -> record.copy(location = "$place") }
    }

    override suspend fun refresh() {
        val record = store.value.current()
        val paths = record.projects.map { project -> project.path }
        val absent = withContext(dispatcher) {
            paths.filterNot { path -> directoryOf(path)?.isDirectory() == true }
        }
        missing.value = absent.toSet()
    }

    suspend fun sweep() {
        if (!store.isKept) return
        val record = store.value.current()
        states.sweep(record.projects.mapNotNullTo(mutableSetOf()) { project -> keyOf(project.path) })
    }

    private fun keyOf(path: String): String? = directoryOf(path)?.stableKey()

    private fun recordOf(kept: RecentProjectsRecord, missing: Set<String>): ShelfRecord = ShelfRecord(
        location = kept.location ?: "${home.resolve(DEFAULT_LOCATION)}",
        home = "$home",
        projects = kept.projects,
        missing = missing,
    )
}
