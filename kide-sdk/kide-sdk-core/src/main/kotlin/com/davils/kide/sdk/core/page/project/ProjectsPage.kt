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

import com.davils.kide.sdk.core.page.Page

/**
 * The page with the projects, which Kide shows while no project is open.
 *
 * @since 1.0.0
 */
public interface ProjectsPage : Page<ProjectsPageState> {
    /**
     * Searches the list.
     *
     * @param query what the name or the directory of a project contains, or an empty text for every project.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun search(query: String)

    /**
     * Sorts the list.
     *
     * @param column what it is sorted by.
     * @param isDescending whether the largest value comes first.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun sort(column: ProjectColumn, isDescending: Boolean = column == ProjectColumn.Opened)

    /**
     * Opens a project of the list. Nothing happens if it is not in the list, its directory is gone or Kide opens
     * another one.
     *
     * @param project the project.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun open(project: RecentProject)

    /**
     * Takes a project from the list. Its files stay.
     *
     * @param project the project.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun forget(project: RecentProject)

    /**
     * Goes on to the page that creates a project.
     *
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun create()
}
