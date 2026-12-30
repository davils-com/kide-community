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

package com.davils.kide.sdk.core.page.project

/**
 * What the page with the projects shows.
 *
 * Immutable and thread-safe.
 *
 * @param projects every project of the list, in the order of the page.
 * @param shown the ones that match the search, in the order of the page.
 * @property query what the user searches for, or an empty text.
 * @property column what the list is sorted by.
 * @property isDescending whether the largest value comes first.
 * @property isBusy whether Kide opens a project right now, during which it opens no other.
 * @since 1.0.0
 */
public class ProjectsPageState(
    projects: List<RecentProject>,
    shown: List<RecentProject> = projects,
    public val query: String = "",
    public val column: ProjectColumn = ProjectColumn.Opened,
    public val isDescending: Boolean = column == ProjectColumn.Opened,
    public val isBusy: Boolean = false,
) {
    /**
     * Every project of the list, in the order of the page.
     *
     * @since 1.0.0
     */
    public val projects: List<RecentProject> = buildList { addAll(projects) }

    /**
     * The projects that match the search, in the order of the page.
     *
     * @since 1.0.0
     */
    public val shown: List<RecentProject> = buildList { addAll(shown) }

    override fun toString(): String = "ProjectsPageState(projects=${projects.size}, shown=${shown.size})"
}
