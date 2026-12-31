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

package com.davils.kide.engine.core.presentation.window.project.controller

import com.davils.kide.engine.core.domain.model.Heading
import com.davils.kide.engine.core.domain.model.notice.ShownNotice
import com.davils.kide.engine.core.domain.model.project.MenuShape
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kiro.application.core.controller.ControllerState

internal data class ProjectState(
    val project: Project?,
    val notices: List<ShownNotice> = emptyList(),
    val headings: List<Heading> = emptyList(),
    val recent: List<RecentProject> = emptyList(),
    val isWide: Boolean = true,
    val menu: MenuShape = project?.menu ?: MenuShape(),
    val isMenuOpen: Boolean = menu.isOpen,
    val isPaletteShown: Boolean = false,
) : ControllerState {
    val isMissing: Boolean get() = project?.isMissing == true

    val unread: Int get() = notices.count { notice -> !notice.isRead }

    val others: List<RecentProject>
        get() = recent.filterNot { found -> found.isMissing || found.path == project?.path }
}
