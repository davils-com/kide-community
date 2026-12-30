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
import com.davils.kide.engine.core.domain.model.project.ProjectKind
import com.davils.kide.engine.core.domain.model.project.ProjectPlan
import com.davils.kide.engine.core.domain.model.project.ProjectProblem
import com.davils.kiro.application.core.controller.ControllerState

internal data class NewProjectState(
    val project: NewProject,
    val kinds: List<ProjectKind> = emptyList(),
    val plan: ProjectPlan = ProjectPlan(path = null, problem = null),
    val failure: ProjectProblem? = null,
    val isNamed: Boolean = false,
    val isBusy: Boolean = false,
) : ControllerState {
    private val shown: ProjectProblem? = plan.problem.takeIf { isNamed || plan.problem != ProjectProblem.NoName }

    val nameProblem: ProjectProblem? = shown?.takeIf { problem -> problem.isAboutName }

    val locationProblem: ProjectProblem? = shown?.takeIf { problem -> problem.isAboutLocation }

    val atFields: List<ProjectProblem> = listOfNotNull(nameProblem, locationProblem)

    val kind: ProjectKind? = kinds.find { kind -> kind.id == project.kind }
}
