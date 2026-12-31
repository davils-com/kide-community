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

package com.davils.kide.engine.core.app.addon

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.core.service.Capability
import com.davils.katalog.directories.StorageDirectories
import com.davils.katalog.directories.directories
import com.davils.kide.engine.core.app.addon.log.logging
import com.davils.kide.engine.core.app.addon.menubar.EngineMenu
import com.davils.kide.engine.core.app.addon.notice.noticesAddon
import com.davils.kide.engine.core.app.addon.onboarding.OnboardingGate
import com.davils.kide.engine.core.app.addon.onboarding.onboardingAddon
import com.davils.kide.engine.core.app.addon.plugin.PluginOptions
import com.davils.kide.engine.core.app.addon.plugin.PluginPages
import com.davils.kide.engine.core.app.addon.plugin.contributionsAddon
import com.davils.kide.engine.core.app.addon.plugin.pluginsAddon
import com.davils.kide.engine.core.app.addon.project.EngineAccess
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.app.addon.project.projectsAddon
import com.davils.kide.engine.core.app.addon.project.recentProjectsAddon
import com.davils.kide.engine.core.app.addon.settings.settingsAddon
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.sdk.core.Capabilities
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.FileSystemBuilder
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.process.ProcessBuilder
import kotlinx.coroutines.Deferred

private val GRANTED: Set<Capability> = setOf(Capabilities.FILES, Capabilities.PAGES, Capabilities.PROJECTS)

internal fun HostBuilder.engineAddons(
    host: Deferred<Host>,
    options: PluginOptions = PluginOptions(),
    process: ProcessBuilder.() -> Unit = {},
    files: FileSystemBuilder.() -> Unit = {},
    places: StorageDirectories = directories { application = Product.ID },
) {
    grants { _, capability -> capability in GRANTED }
    logging()
    install(Process) { process() }
    install(FileSystem) { files() }
    config()
    translation()
    shortcuts()
    val gate = OnboardingGate()
    val projects = projectsAddon()
    val recent = recentProjectsAddon()
    val onboarding = onboardingAddon(gate)
    val running = RunningAddons(host)
    val plugins = pluginsAddon(host = host, options = options)
    val notices = noticesAddon(projects = projects, plugins = plugins)
    val settings = settingsAddon(directories = places, plugins = plugins, gate = gate)
    val access = EngineAccess(
        running = running,
        projectsAddon = projects,
        recentAddon = recent,
        onboardingAddon = onboarding,
        noticesAddon = notices,
        settingsAddon = settings,
    )
    val windows = EngineWindows(access = access, onboardingDue = gate.due)
    install(projects)
    install(recent)
    install(onboarding)
    val contributions = contributionsAddon(plugins)
    val pages = PluginPages(
        findContributions = { running.of(contributions) },
        findPlugins = { running.of(plugins) },
        findHandles = { running.of(notices).plugins },
        onNotice = { notice, plugin ->
            running.of(notices).service.show(notice = notice, source = plugin?.name, plugin = plugin?.id)
        },
    )
    val menu = EngineMenu(access = access, windows = windows, gate = gate)
    navigation(settings = settings, windows = windows, plugins = pages, menu = menu)
    install(plugins)
    install(contributions)
    install(notices)
    install(settings)
    install(mainWindowAddon(host = host, menu = menu))
    desktop(settings = settings, gate = gate)
}
