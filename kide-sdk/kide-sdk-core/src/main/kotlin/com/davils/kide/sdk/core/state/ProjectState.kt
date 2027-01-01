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

package com.davils.kide.sdk.core.state

import com.davils.kide.sdk.core.project.Project

/**
 * What a plugin remembers for each project, such as what was open in it. A plugin declares it with `state` in its
 * description.
 *
 * Kide keeps it in a file of its own beside what it remembers itself. It never lies in the directory of the project,
 * which other people share, and goes with the project when the user takes it off the list. It is no place for a secret,
 * nor for anything the user would miss.
 *
 * Thread-safe.
 *
 * @param T what is remembered.
 * @since 1.0.0
 */
public interface ProjectState<T> {
    /**
     * Reads what is remembered for a project.
     *
     * @param project the project.
     * @return the value, which has its defaults as long as nothing was remembered, or `null` if the file cannot be
     *   read.
     * @since 1.0.0
     */
    public suspend fun read(project: Project): T?

    /**
     * Changes what is remembered for a project.
     *
     * A file that a newer version of the plugin wrote is left as it is, and the change is given up.
     *
     * @param project the project.
     * @param change returns the new value for the one that is remembered.
     * @return whether nothing went wrong.
     * @since 1.0.0
     */
    public suspend fun update(project: Project, change: (T) -> T): Boolean
}
