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

package com.davils.kide.engine.core.presentation.window.project.slot

import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.home.HomePage
import com.davils.kide.sdk.core.page.home.HomePageState
import kotlinx.coroutines.flow.StateFlow
import com.davils.kide.sdk.core.project.Project as SharedProject

internal class PluginHomePage(
    private val link: PageLink<HomePageState>,
    private val access: PageAccess,
    private val controller: ProjectController,
) : HomePage {
    override val state: StateFlow<HomePageState> get() = link.state

    override fun close() {
        link.change(access, controller::close)
    }
}

internal fun sharedOf(project: Project): HomePageState = HomePageState(
    project = SharedProject(name = project.name, root = project.root),
    isMissing = project.isMissing,
)
