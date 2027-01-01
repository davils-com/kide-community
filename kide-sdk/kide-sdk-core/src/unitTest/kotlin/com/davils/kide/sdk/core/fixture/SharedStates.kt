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
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kide.sdk.core.state.StateDefinitions
import com.davils.kide.sdk.core.state.StateFiles
import com.davils.konfig.core.ConfigDefinition

internal class SharedStates : StateFiles {
    val asked: MutableList<String> = mutableListOf()

    override fun <T> of(plugin: AddonId, definition: ConfigDefinition<T>): ProjectState<T> = object : ProjectState<T> {
        override suspend fun read(project: Project): T? {
            asked += "read $plugin ${definition.id} ${project.name}"
            return null
        }

        override suspend fun update(project: Project, change: (T) -> T): Boolean {
            asked += "update $plugin ${definition.id} ${project.name}"
            return true
        }
    }
}

internal val SharedStatesAddon: Addon<UnconfiguredBuilder, Unconfigured, SharedStates> =
    createAddon(id = StateFiles.ADDON) {
        val _ = declare(StateDefinitions)
        start { SharedStates() }
    }
