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

package com.davils.kide.sdk.core.project

import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.domain.LiveValue
import kotlinx.coroutines.flow.StateFlow

/**
 * The projects that are open in Kide, each of which has a window of its own.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface Projects {
    /**
     * The open projects, in the order they were opened. The files of a project can be reached until it is gone from
     * here.
     *
     * @since 1.0.0
     */
    public val open: StateFlow<List<Project>>

    /**
     * The project of the window the user worked in last, or `null` while none is open.
     *
     * A page asks for the project of its own window with [currentProject] instead.
     *
     * @since 1.0.0
     */
    public val focused: StateFlow<Project?>

    /**
     * Finds the project of a window, also of one a tab or a tool window was taken out into.
     *
     * @param window the window.
     * @return the project while it is open, and `null` for a window that belongs to none, such as the settings.
     * @since 1.0.0
     */
    public fun of(window: WindowHandle): LiveValue<Project?>

    /**
     * Returns the directory of a project as the system names it, such as `/home/ada/shop`.
     *
     * It is for a program of the system that works in the project, such as a shell. A plugin reads and writes the
     * files of a project below [Project.root].
     *
     * @param project the project.
     * @return the directory, or `null` if the project is not open.
     * @since 1.0.0
     */
    public fun folderOf(project: Project): String?

    /**
     * The addon that offers the projects.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the addon whose value is the [Projects].
         *
         * @since 1.0.0
         */
        public const val ADDON: String = "com.davils.kide.projects"
    }
}
