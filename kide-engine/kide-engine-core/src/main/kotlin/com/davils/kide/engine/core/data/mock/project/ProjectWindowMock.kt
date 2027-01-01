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

import com.davils.kide.engine.core.data.source.project.ProjectWindowSource
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowStore
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class ProjectWindowMock :
    ProjectWindowSource,
    Projects,
    Mock {
    private val nothing: MutableStateFlow<Project?> = MutableStateFlow(null)

    private val places: MutableStateFlow<Map<WindowId, String>> = MutableStateFlow(emptyMap())

    val shown: StateFlow<Map<WindowId, String>> = places.asStateFlow()

    override val startSize: WindowStore? = null

    override val open: StateFlow<List<Project>> = MutableStateFlow(emptyList())

    override val focused: StateFlow<Project?> = nothing.asStateFlow()

    override fun of(window: WindowHandle): LiveValue<Project?> = nothing.asLiveValue()

    override fun folderOf(project: Project): String? = null

    override fun sizeOf(key: String): WindowStore? = null

    override fun layoutOf(key: String): WorkspaceStore? = null

    override fun show(window: WindowId, key: String) {
        places.update { known -> known + (window to key) }
    }

    override fun focus(key: String?): Unit = Unit

    override suspend fun check(): Unit = Unit
}
