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

package com.davils.kide.sdk.testing

import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.testing.internal.PluginHost
import com.davils.kiro.application.addon.desktop.testing.TestTray
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.testing.TestNavigation
import kotlinx.io.bytestring.encodeToByteString

/**
 * A plugin that runs in a test, see [testPlugin].
 *
 * @since 1.0.0
 */
public class PluginTest<S : Any> internal constructor(private val host: PluginHost, state: S) {
    /**
     * What the plugin created in its `start`.
     *
     * @since 1.0.0
     */
    public val state: S = state

    /**
     * The windows and the pages, for a test that needs more than [open].
     *
     * @since 1.0.0
     */
    public val navigation: TestNavigation get() = host.navigation

    /**
     * The entries the plugin adds to the menu of the tray, to read and to choose.
     *
     * @since 1.0.0
     */
    public val tray: TestTray get() = host.tray

    /**
     * Opens the page of [route] in the main window.
     *
     * @param route the route.
     * @return whether there is such a page.
     * @since 1.0.0
     */
    public suspend fun open(route: Route): Boolean = host.open(route)

    /**
     * Opens a project in a directory of its own, which is deleted after the test.
     *
     * @param name the name of the project.
     * @param files the text of its files by their path below the directory.
     * @return the project, which [com.davils.kide.sdk.core.project.Projects] shows until [closeProject].
     * @throws IllegalStateException if a file cannot be written.
     * @since 1.0.0
     */
    public suspend fun openProject(name: String, files: Map<String, String> = emptyMap()): Project =
        host.openProject(name = name, files = files.mapValues { [_, text] -> text.encodeToByteString() })

    /**
     * Creates a project from a template of the plugin and opens it.
     *
     * @param template the id of the template within the plugin, as `projectTemplate` names it.
     * @param name the name of the project.
     * @return the project.
     * @throws IllegalArgumentException if the template breaks a rule.
     * @throws IllegalStateException if the plugin offers no such template or a file cannot be written.
     * @since 1.0.0
     */
    public suspend fun createProject(template: String, name: String): Project =
        host.createProject(template = template, name = name)

    /**
     * Closes [project], as Kide does with its window. Its files cannot be reached any more.
     *
     * @param project the project.
     * @return whether it was open.
     * @since 1.0.0
     */
    public suspend fun closeProject(project: Project): Boolean = host.closeProject(project)

    /**
     * Unloads the plugin as Kide does when it is switched off.
     *
     * @return whether nothing of the plugin was left behind.
     * @since 1.0.0
     */
    public suspend fun unload(): Boolean = host.unload()
}
