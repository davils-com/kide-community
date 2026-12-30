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

package com.davils.kide.engine.core.presentation.window.start.controller.project

import com.davils.kide.engine.core.domain.model.project.NewProject
import com.davils.kide.engine.core.domain.usecase.project.CreateProject
import com.davils.kide.engine.core.domain.usecase.project.PlanProject
import com.davils.kide.engine.core.domain.usecase.project.WatchProjectKinds
import com.davils.kide.engine.core.domain.usecase.project.WatchRecentProjects
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class NewProjectController(
    watchRecent: WatchRecentProjects,
    private val watchKinds: WatchProjectKinds,
    private val planProject: PlanProject,
    private val createProject: CreateProject,
    private val entrance: ProjectEntrance,
    private val onLeave: suspend () -> Unit,
) : StatefulController<NewProjectState>(
    initial = NewProjectState(
        project = NewProject(name = "", location = watchRecent().current().location),
        kinds = watchKinds().current(),
    ),
) {
    override suspend fun onStart() {
        observe(watchKinds().changes) { state, kinds -> state.copy(kinds = kinds) }
        val projects = state.map { state -> state.project }
        launch { projects.distinctUntilChanged().collectLatest(::plan) }
    }

    fun rename(name: String) {
        update { state -> state.copy(project = state.project.copy(name = name), isNamed = true, failure = null) }
    }

    fun relocate(location: String) {
        update { state -> state.copy(project = state.project.copy(location = location), failure = null) }
    }

    fun choose(kind: String?) {
        update { state -> state.copy(project = state.project.copy(kind = kind), failure = null) }
    }

    fun create() {
        val isBegun = updateIf({ state -> !state.isBusy }) { state ->
            state.copy(isBusy = true, isNamed = true, failure = null)
        }
        if (isBegun) launch { finish() }
    }

    fun leave() {
        launch { onLeave() }
    }

    private suspend fun plan(project: NewProject) {
        val plan = planProject(project)
        val _ = updateIf({ state -> state.project == project }) { state -> state.copy(plan = plan) }
    }

    private suspend fun finish() {
        try {
            val current = state.value
            val project = current.project.copy(kind = current.kind?.id)
            val problem = entrance.enter { createProject(project) }
            plan(current.project)
            update { state -> state.copy(failure = problem?.takeUnless { found -> found in state.atFields }) }
        } finally {
            update { state -> state.copy(isBusy = false) }
        }
    }
}
