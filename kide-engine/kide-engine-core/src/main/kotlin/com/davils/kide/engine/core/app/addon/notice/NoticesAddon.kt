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

package com.davils.kide.engine.core.app.addon.notice

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.engine.core.app.addon.plugin.PluginsAddon
import com.davils.kide.engine.core.app.addon.project.ProjectsAddon
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.service.notice.NoticeLog
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.sdk.core.plugin.PluginHandles
import com.davils.kiro.application.addon.translation.Translation
import kotlinx.coroutines.launch

private const val ID: String = "com.davils.kide.notices"

internal typealias NoticesAddon = Addon<UnconfiguredBuilder, Unconfigured, RunningNotices>

internal fun noticesAddon(projects: ProjectsAddon, plugins: PluginsAddon): NoticesAddon = createAddon(id = ID) {
    val handles = declare(PluginHandles)
    val open = requires(projects)
    val installed = requires(plugins)
    val translator = requires(Translation)
    start {
        val service = NoticeService(log = NoticeLog(logger))
        val engine = EngineNotices(
            service = service,
            projects = ProjectRepository(open.get()),
            plugins = PluginRepository(installed.get()),
        )
        val told = PluginNotices(service = service, formats = { translator.get().formats.value })
        scope.launch { engine.follow() }
        scope.launch { told.follow(handles.values) }
        RunningNotices(service = service, handles = handles.values)
    }
}
