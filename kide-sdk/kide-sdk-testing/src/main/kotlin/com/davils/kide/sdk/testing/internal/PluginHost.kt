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

package com.davils.kide.sdk.testing.internal

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.write
import com.davils.katalog.directories.HostPath
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.plugin.PluginEnvironment
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.slot.Injection
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kide.sdk.core.terminal.terminalExchange
import com.davils.kide.sdk.testing.internal.page.CollectedInjections
import com.davils.kide.sdk.testing.internal.project.CollectedTemplates
import com.davils.kide.sdk.testing.internal.project.TestProjects
import com.davils.kide.sdk.testing.internal.project.openProjects
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.desktop.testing.TestTray
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.application.testing.testNavigation
import com.davils.konfig.core.ConfigDefinition
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString
import java.nio.file.Path
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.katalog.core.path.Path as StoragePath

private val SETTLING: Duration = 1.seconds

internal class PluginHost private constructor(
    val navigation: TestNavigation,
    private val id: AddonId,
    private val scope: CoroutineScope,
    private val projects: TestProjects,
    private val collected: CollectedServices,
) {
    val services: Services get() = collected.found

    val project: StateFlow<Project?> get() = projects.focused

    val tray: TestTray
        get() {
            val extensions = part(CollectedTray)
            val session = TestSession(navigation = navigation, scope = scope)
            val entries = extensions.values.value.map { extension -> extension.value }
            return TestTray(session = session, entries = entries)
        }

    val notices: StateFlow<List<Notice>> get() = part(CollectedNotices)

    val configurations: List<ConfigDefinition<*>>
        get() {
            val pages = part(CollectedSettings).values.value
            val states = part(CollectedStates).definitions.values.value
            return pages.map { page -> page.value.definition } + states.map { state -> state.value.definition }
        }

    @Suppress("UNCHECKED_CAST")
    fun injectionTo(slot: Slot<*>): Injection<Any>? {
        val extensions = part(CollectedInjections)
        val added = extensions.values.value.map { extension -> extension.value }
        return added.find { injection -> injection.slot === slot } as Injection<Any>?
    }

    private fun <T : Any> part(addon: Addon<*, *, T>): T {
        val found = navigation.host.addons.find(addon)
        return checkNotNull(found) { "The host runs without ${addon.id}" }
    }

    suspend fun window(): WindowHandle = navigation.awaitWindow(MainWindow)

    suspend fun open(route: Route): Boolean {
        val pages = window().pages
        val known = navigation.router.destinations
        val arrived = withTimeoutOrNull(SETTLING) {
            known.first { found -> found.any { destination -> destination.routeClass == route::class } }
        }
        return arrived != null && pages.navigate(route).isSuccess
    }

    suspend fun openProject(name: String, files: Map<String, ByteString>): Project =
        projects.open(disk = part(FileSystem), name = name, files = files)

    suspend fun createProject(template: String, name: String): Project {
        val extensions = part(CollectedTemplates)
        val templates = extensions.values.value.map { extension -> extension.value }
        val wanted = "$id.$template"
        val found = checkNotNull(templates.find { offered -> offered.id == wanted }) { "There is no template $wanted" }
        val files = found.filesOf(name).associate { file -> "${file.path}" to file.content }
        return openProject(name = name, files = files)
    }

    suspend fun closeProject(project: Project): Boolean = projects.close(disk = part(FileSystem), project = project)

    suspend fun unload(): Boolean {
        val unloaded = navigation.host.unload(id)
        return unloaded.getOrNull()?.isClean == true
    }

    suspend fun stop() {
        val _ = navigation.stop()
    }

    private suspend fun configure(settings: String) {
        val files = part(FileSystem)
        val name = id.value.replace(oldChar = '.', newChar = '-')
        val written = files.write(StoragePath.parse("config://$name.yaml"), settings.encodeToByteString())
        check(written is FileResult.Success) { "The settings of the plugin cannot be written" }
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun <S : Any> load(addon: Addon<*, *, *>): S {
        val loaded = navigation.host.load(addon as Addon<UnconfiguredBuilder, Unconfigured, Any>)
        loaded.failureOrNull()?.let { failure -> error("The plugin $id does not start: $failure") }
        return checkNotNull(navigation.host.addons.find(id, Any::class)) { "The plugin $id is not there" } as S
    }

    companion object {
        suspend fun <S : Any> started(
            scope: CoroutineScope,
            root: Path,
            plugin: Plugin<S>,
            settings: String?,
            services: CollectedServices,
        ): Pair<PluginHost, S> {
            val addon = plugin.addon()
            val projects = TestProjects(root.resolve("projects"))
            val navigation =
                navigationOf(scope = scope, root = root, projects = openProjects(projects), services = services.addon)
            val host = PluginHost(
                navigation = navigation,
                id = addon.id,
                scope = scope,
                projects = projects,
                collected = services,
            )
            settings?.let { text -> host.configure(text) }
            return host to host.load(addon)
        }

        private suspend fun navigationOf(
            scope: CoroutineScope,
            root: Path,
            projects: Addon<UnconfiguredBuilder, Unconfigured, Projects>,
            services: Addon<UnconfiguredBuilder, Unconfigured, PluginEnvironment>,
        ): TestNavigation = testNavigation(
            scope = scope,
            host = {
                install(FileSystem) { directories { portableRoot = HostPath.parse("$root") } }
                install(Shortcuts)
                install(Config)
                install(CollectedSettings)
                install(CollectedTray)
                install(CollectedTemplates)
                install(CollectedInjections)
                install(CollectedNotices)
                install(collectedSecrets())
                install(projects)
                install(CollectedStates)
                install(terminalExchange())
                install(services)
                install(testFolders(root))
            },
        ) {
            windows(MainWindow)
            destinations(Start)
            menus(KideBar)
        }
    }
}
