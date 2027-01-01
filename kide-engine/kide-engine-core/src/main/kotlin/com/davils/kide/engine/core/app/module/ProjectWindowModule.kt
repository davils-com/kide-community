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

package com.davils.kide.engine.core.app.module

import com.davils.kide.engine.core.app.ProjectKey
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.app.addon.settings.SettingsEntrance
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectLinks
import com.davils.kide.engine.core.presentation.window.project.controller.home.HomeController
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kontext.core.Module
import com.davils.kontext.core.module

internal val projectWindowModule: Module = module("kide.project") {
    scope(Scopes.Project) {
        provided<WindowHandle>()
        provided<ProjectKey>()
        scoped {
            val project = get<ProjectKey>().value
            val window = get<WindowHandle>()
            val windows = get<EngineWindows>()
            val settings = get<SettingsEntrance>()
            ProjectLinks(
                onClose = { windows.leave(project) },
                onOpen = { route -> val _ = window.workspace?.open(route) },
                onSettings = { route -> settings.open(route) },
                onProject = windows::open,
            )
        }
        factory {
            ProjectController(
                key = get<ProjectKey>().value,
                watchProject = get(),
                keepMenu = get(),
                watchNotices = get(),
                readNotices = get(),
                removeNotice = get(),
                clearNotices = get(),
                watchHeadings = get(),
                watchRecent = get(),
                links = get(),
            )
        }
        factory {
            HomeController(
                key = get<ProjectKey>().value,
                watchProject = get(),
                onClose = get<ProjectLinks>().onClose,
            )
        }
    }
}
