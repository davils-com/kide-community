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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.ProjectContent
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kide.sdk.testing.internal.PluginHost
import com.davils.kide.sdk.testing.internal.WorkspaceShell
import com.davils.kide.sdk.testing.internal.page.SlotScopes
import com.davils.kide.sdk.testing.menubar.TestMenuBar
import com.davils.kide.sdk.testing.page.TestPages
import com.davils.kiro.application.addon.desktop.testing.TestTray
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.application.testing.configuration.ConfigurationContract
import kotlinx.coroutines.flow.StateFlow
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
     * The menu bar with what the plugin adds to it, to read and to choose.
     *
     * @since 1.0.0
     */
    public val menuBar: TestMenuBar = TestMenuBar(host)

    /**
     * The pages of Kide the plugin adds to with `inject`: what they show, and what the plugin did there.
     *
     * @since 1.0.0
     */
    public val pages: TestPages = TestPages()

    /**
     * What the plugin told the user with `notices`, the oldest first.
     *
     * @since 1.0.0
     */
    public val notices: StateFlow<List<Notice>> get() = host.notices

    /**
     * The services of the plugin and those of Kide, as the plugin finds them.
     *
     * @since 1.0.0
     */
    public val services: Services get() = host.services

    /**
     * The settings the plugin declares, to check that none a released version wrote is lost to this one.
     *
     * ```
     * testPlugin(HelloPlugin()) { configurations.verify() }
     * ```
     *
     * It compares them with the directory `configurations` of the module, which belongs in the repository, and freezes
     * a new version there when the test runs with the environment variable [ConfigurationContract.FREEZING].
     *
     * @since 1.0.0
     */
    public val configurations: ConfigurationContract get() = ConfigurationContract(host.configurations)

    private val scopes: SlotScopes = SlotScopes(pages)

    /**
     * Draws what the plugin adds to a page of Kide with `inject`, and nothing if it adds nothing or was unloaded. At
     * [com.davils.kide.sdk.core.slot.Slots.Projects.Row] it draws one for each project that [pages] shows now.
     *
     * ```
     * runComposeUiTest {
     *     setContent { Added(Slots.Projects.Toolbar) }
     *     onNodeWithText("Notes").performClick()
     *     pages.projects.calls shouldBe listOf(PageCall("search", "notes"))
     * }
     * ```
     *
     * @param slot the place on the page.
     * @since 1.0.0
     */
    @Composable
    public fun Added(slot: Slot<*>) {
        val injection = remember(slot) { host.injectionTo(slot) } ?: return
        val drawn = remember(injection) { scopes.of(slot = slot, access = injection.access) }
        if (injection.isShown) drawn.forEach { scope -> injection.Content(scope) }
    }

    /**
     * Draws the main window as Kide draws that of a project: the pages of the plugin that are open as tabs, its tool
     * windows with their icons at the edges, and every page [open] opened. It has no menu, which Kide draws itself.
     *
     * ```
     * open(ProblemsRoute) shouldBe true
     * runComposeUiTest {
     *     setContent { Window() }
     *     onNodeWithText("No problems").assertIsDisplayed()
     * }
     * ```
     *
     * @since 1.0.0
     */
    @Composable
    public fun Window() {
        val window by produceState<WindowHandle?>(initialValue = null) { value = host.window() }
        val project by host.project.collectAsState()
        val shown = window ?: return
        val content = remember(shown) {
            movableContentOf { WindowContent(router = navigation.router, window = shown, shell = WorkspaceShell) }
        }
        project?.let { open -> ProjectContent(open) { content() } } ?: content()
    }

    /**
     * Opens the page or the tool window of [route] in the main window.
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
