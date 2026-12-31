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

package com.davils.kide.sdk.core.menubar

import com.davils.kide.sdk.core.project.Project
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.core.domain.LiveValue

/**
 * The window whose menu bar shows an entry of a plugin.
 *
 * Every project has a window of its own, so an entry can show something else in each of them. On macOS the bar belongs
 * to the system and is there for every window of Kide, also for one without a project, such as the settings.
 *
 * @since 1.0.0
 */
public class MenuBarWindow internal constructor(
    private val pages: PageRouter,
    private val shown: LiveValue<Project?>,
) {
    /**
     * The project the window shows, also in a window a tab or a tool window was taken out into, or `null` in a window
     * that belongs to none. It is never `null` for an entry that needs a project.
     *
     * @since 1.0.0
     */
    public val project: Project? get() = shown.current()

    /**
     * Opens the page or the tool window of [route] in this window, as the menu at its side does.
     *
     * @param route the route.
     * @return whether the window shows it now; `false` in a window that belongs to no project.
     * @since 1.0.0
     */
    public suspend fun open(route: Route): Boolean {
        if (project == null) return false
        val result = pages.navigate(route)
        return result.isSuccess
    }

    /**
     * Shows whether the window belongs to a project, never its name.
     *
     * @return the window as text.
     * @since 1.0.0
     */
    override fun toString(): String = "MenuBarWindow(hasProject=${project != null})"
}
