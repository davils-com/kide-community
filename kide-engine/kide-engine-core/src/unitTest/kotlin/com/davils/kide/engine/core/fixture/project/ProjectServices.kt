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

package com.davils.kide.engine.core.fixture.project

import com.davils.katalog.core.FileSystem
import com.davils.kide.engine.core.data.service.project.ProjectFiles
import com.davils.kide.engine.core.data.service.project.ProjectLayouts
import com.davils.kide.engine.core.data.service.project.ProjectLog
import com.davils.kide.engine.core.data.service.project.ProjectMenus
import com.davils.kide.engine.core.data.service.project.ProjectService
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.data.service.window.WindowSizes
import com.davils.kide.sdk.core.project.template.ProjectTemplate
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File

internal suspend fun projectsIn(root: File, block: suspend (ProjectService) -> Unit) {
    withFiles(root) { files, scope -> block(projectsOf(files, scope)) }
}

internal fun projectsOf(files: FileSystem, scope: CoroutineScope): ProjectService {
    val templates = MutableStateFlow(emptyList<ProjectTemplate>())
    val faults = StateFaults(Logger.None)
    return ProjectService(
        files = files,
        project = ProjectFiles(files = files, scope = scope),
        menus = ProjectMenus(files = files, scope = scope, faults = faults),
        sizes = WindowSizes(files = files, scope = scope, faults = faults),
        layouts = ProjectLayouts(files = files, scope = scope),
        offered = templates.asLiveValue(),
        log = ProjectLog(Logger.None),
    )
}
