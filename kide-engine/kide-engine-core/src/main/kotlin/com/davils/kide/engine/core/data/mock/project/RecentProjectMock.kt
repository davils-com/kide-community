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

package com.davils.kide.engine.core.data.mock.project

import com.davils.kide.engine.core.data.dto.project.RecentProjectRecord
import com.davils.kide.engine.core.data.dto.project.ShelfRecord
import com.davils.kide.engine.core.data.source.project.RecentProjectSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

internal class RecentProjectMock(
    projects: List<RecentProjectRecord> = emptyList(),
    missing: Set<String> = emptySet(),
) : RecentProjectSource,
    Mock {
    private val kept: MutableStateFlow<ShelfRecord> = MutableStateFlow(
        ShelfRecord(location = "/home/ada/Projects", home = "/home/ada", projects = projects, missing = missing),
    )
    var refreshed: Int = 0
        private set

    override val records: LiveValue<ShelfRecord> = kept.asLiveValue()

    override suspend fun put(path: String, name: String) {
        val project = RecentProjectRecord(path = path, name = name, opened = Instant.DISTANT_PAST)
        kept.update { shelf -> shelf.copy(projects = listOf(project) + shelf.without(path)) }
    }

    override suspend fun remove(path: String) {
        kept.update { shelf -> shelf.copy(projects = shelf.without(path)) }
    }

    override suspend fun settle(location: String) {
        kept.update { shelf -> shelf.copy(location = location) }
    }

    override suspend fun refresh() {
        refreshed += 1
    }

    private fun ShelfRecord.without(path: String): List<RecentProjectRecord> =
        projects.filterNot { project -> project.path == path }
}
