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

package com.davils.kide.engine.core.app.addon.project

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.data.service.project.ProjectLog
import com.davils.kide.engine.core.data.service.project.ProjectStates
import com.davils.kide.engine.core.data.service.project.RecentProjectService
import com.davils.kide.engine.core.data.service.project.RecentProjectStore
import com.davils.kiro.application.addon.filesystem.FileSystem
import kotlinx.coroutines.launch

private const val ID: String = "com.davils.kide.projects.recent"

internal typealias RecentProjectsAddon = Addon<UnconfiguredBuilder, Unconfigured, RecentProjectRepository>

internal fun recentProjectsAddon(): RecentProjectsAddon = createAddon(id = ID) {
    val files = requires(FileSystem)
    start {
        val store = RecentProjectStore.opened(files = files.get(), scope = scope, log = ProjectLog(logger))
        val service = RecentProjectService(store = store, states = ProjectStates(files.get()))
        scope.launch { service.sweep() }
        RecentProjectRepository(service)
    }
}
