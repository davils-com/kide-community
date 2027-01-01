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

import com.davils.kide.engine.core.data.mock.HeadingMock
import com.davils.kide.engine.core.data.mock.project.RecentProjectMock
import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.data.repository.notice.NoticeRepository
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.repository.project.RecentProjectRepository
import com.davils.kide.engine.core.data.service.notice.NoticeLog
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.engine.core.fixture.controller.projectControllerOf
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectLinks
import com.davils.kore.kheck.Logger

internal class ProjectParts(
    private val links: ProjectLinks = ProjectLinks(),
    private val headings: HeadingMock = HeadingMock(),
    private val recent: RecentProjectMock = RecentProjectMock(),
    val notices: NoticeService = NoticeService(NoticeLog(Logger.None)),
) {
    fun controllerOf(key: String, projects: ProjectRepository): ProjectController = projectControllerOf(
        key = key,
        projects = projects,
        notices = NoticeRepository(notices),
        headings = HeadingRepository(headings),
        recent = RecentProjectRepository(recent),
        links = links,
    )
}
