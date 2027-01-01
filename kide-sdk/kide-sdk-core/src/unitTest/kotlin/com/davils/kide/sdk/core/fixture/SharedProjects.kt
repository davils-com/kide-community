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

package com.davils.kide.sdk.core.fixture

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class SharedProjects : Projects {
    private val opened: MutableStateFlow<List<Project>> = MutableStateFlow(emptyList())
    private val worked: MutableStateFlow<Project?> = MutableStateFlow(null)

    override val open: StateFlow<List<Project>> = opened.asStateFlow()

    override val focused: StateFlow<Project?> = worked.asStateFlow()

    override fun of(window: WindowHandle): LiveValue<Project?> = focused.asLiveValue()

    override fun folderOf(project: Project): String? = "/${project.name}".takeIf { project in opened.value }

    fun show(name: String): Project {
        val project = Project(name = name, root = Path.parse("project-1://"))
        opened.value = listOf(project)
        worked.value = project
        return project
    }

    fun close() {
        opened.value = emptyList()
        worked.value = null
    }
}

internal val SharedProjectsAddon: Addon<UnconfiguredBuilder, Unconfigured, SharedProjects> =
    createAddon(id = Projects.ADDON) { start { SharedProjects() } }
