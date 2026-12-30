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

package com.davils.kide.sdk.testing.internal.page

import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.project.ProjectColumn
import com.davils.kide.sdk.core.page.project.ProjectsPage
import com.davils.kide.sdk.core.page.project.ProjectsPageState
import com.davils.kide.sdk.core.page.project.RecentProject
import com.davils.kide.sdk.testing.page.TestPage
import kotlinx.coroutines.flow.StateFlow

internal class CalledProjectsPage(
    private val page: TestPage<ProjectsPageState>,
    private val access: PageAccess,
) : ProjectsPage {
    override val state: StateFlow<ProjectsPageState> get() = page.state

    override fun search(query: String) {
        page.call(access, "search", query)
    }

    override fun sort(column: ProjectColumn, isDescending: Boolean) {
        page.call(access, "sort", column, isDescending)
    }

    override fun open(project: RecentProject) {
        page.call(access, "open", project)
    }

    override fun forget(project: RecentProject) {
        page.call(access, "forget", project)
    }

    override fun create() {
        page.call(access, "create")
    }
}
