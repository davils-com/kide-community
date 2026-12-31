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
import com.davils.kide.engine.core.data.service.project.ProjectFiles
import com.davils.kide.engine.core.data.service.project.ProjectLog
import com.davils.kide.engine.core.data.service.project.ProjectMenus
import com.davils.kide.engine.core.data.service.project.ProjectService
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.project.template.ProjectTemplates
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import kotlinx.coroutines.launch

internal typealias ProjectsAddon = Addon<UnconfiguredBuilder, Unconfigured, ProjectService>

internal fun projectsAddon(): ProjectsAddon = createAddon(id = Projects.ADDON) {
    val files = requires(FileSystem)
    val templates = declare(ProjectTemplates)
    start {
        val offered = templates.values.asLiveValue()
        val service = ProjectService(
            files = files.get(),
            project = ProjectFiles(files = files.get(), scope = scope),
            menus = ProjectMenus(files = files.get(), scope = scope),
            offered = offered.map { extensions -> extensions.map { extension -> extension.value } },
            log = ProjectLog(logger),
        )
        scope.launch { service.follow() }
        service
    }
}
