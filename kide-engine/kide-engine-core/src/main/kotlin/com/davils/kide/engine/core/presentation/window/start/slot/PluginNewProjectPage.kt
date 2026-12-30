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

package com.davils.kide.engine.core.presentation.window.start.slot

import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectState
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.creation.NewProjectPage
import com.davils.kide.sdk.core.page.creation.NewProjectPageState
import com.davils.kide.sdk.core.page.creation.ProjectKind
import kotlinx.coroutines.flow.StateFlow

internal class PluginNewProjectPage(
    private val link: PageLink<NewProjectPageState>,
    private val access: PageAccess,
    private val controller: NewProjectController,
) : NewProjectPage {
    override val state: StateFlow<NewProjectPageState> get() = link.state

    override fun rename(name: String) {
        change { controller.rename(name) }
    }

    override fun relocate(location: String) {
        change { controller.relocate(location) }
    }

    override fun choose(kind: String?) {
        change {
            val kinds = controller.state.value.kinds
            val isOffered = kind == null || kinds.any { offered -> offered.id == kind }
            if (isOffered) controller.choose(kind)
        }
    }

    override fun create() {
        change { controller.create() }
    }

    override fun cancel() {
        change { controller.leave() }
    }

    private fun change(action: () -> Unit) {
        link.change(access) { if (!controller.state.value.isBusy) action() }
    }
}

internal fun sharedOf(state: NewProjectState): NewProjectPageState = NewProjectPageState(
    name = state.project.name,
    location = state.project.location,
    kinds = state.kinds.map { kind -> ProjectKind(id = kind.id, title = kind.title) },
    kind = state.kind?.id,
    isValid = state.plan.path != null && state.plan.problem == null,
    isBusy = state.isBusy,
)
