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
import com.davils.kide.engine.core.app.EngineContainer
import com.davils.kide.engine.core.app.EngineOptions
import com.davils.kide.engine.core.app.OnboardingGate
import com.davils.kide.engine.core.app.addon.log.logging
import com.davils.kide.engine.core.app.addon.plugin.foldersAddon
import com.davils.kide.engine.core.app.addon.plugin.secretsAddon
import com.davils.kide.engine.core.app.addon.plugin.statesAddon
import com.davils.kide.engine.core.app.addon.project.EngineKinds
import com.davils.kide.engine.core.app.addon.project.projectsAddon
import com.davils.kide.engine.core.app.addon.settings.settingsAddon
import com.davils.kide.engine.core.app.module.EnginePlatform
import com.davils.kide.engine.core.app.module.engineModule
import com.davils.kide.engine.core.app.module.platformModule
import com.davils.kide.sdk.core.Capabilities
import com.davils.kide.sdk.core.terminal.terminalExchange
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.FileSystemBuilder
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.process.ProcessBuilder
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.Secrets
import com.davils.kiro.application.addon.secret.SecretsBuilder
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.core.kontext.Kontext
import kotlinx.coroutines.Deferred

private const val LOGGER: String = "com.davils.kide"

private val GRANTED: Set<Capability> = setOf(
    Capabilities.FILES,
    Capabilities.NETWORK,
    Capabilities.PAGES,
    Capabilities.PROJECTS,
    Capabilities.SECRETS,
    Capabilities.TERMINALS,
)

internal fun HostBuilder.engineAddons(
    host: Deferred<Host>,
    options: EngineOptions = EngineOptions(),
    process: ProcessBuilder.() -> Unit = {},
    files: FileSystemBuilder.() -> Unit = {},
    secrets: SecretsBuilder.() -> Unit = {},
    places: StorageDirectories = directories { application = options.application },
) {
    grants { _, capability -> capability in GRANTED }
    logging()
    install(Process) { process() }
    install(FileSystem) { files() }
    install(Secrets) {
        isOpenedAtStart = false
        minimumProtection = Protection.Keychain
        secrets()
    }
    config()
    translation()
    shortcuts()
    val engine = EngineContainer()
    val gate = OnboardingGate()
    val kinds = EngineKinds(engine = engine, gate = gate)
    container(EnginePlatform(host = host, options = options, places = places, gate = gate, kinds = kinds))
    navigation(engine = engine, kinds = kinds, options = options)
    install(projectsAddon())
    install(secretsAddon())
    install(statesAddon())
    install(terminalExchange())
    install(foldersAddon(places))
    install(settingsAddon(engine = engine, kinds = kinds))
    install(mainWindowAddon(engine))
    desktop(engine = engine, gate = gate, options = options)
}

private fun HostBuilder.container(platform: EnginePlatform) {
    val points = pointsAddon()
    install(points)
    install(Kontext) {
        profile = platform.options.profile
        modules(platformModule(platform), engineModule)
        bind(points)
        bind(FileSystem)
        bind(Secrets)
        bind(Config)
        bind(Translation)
        bind(Logging) { logging -> val _ = declare(logging.logger(LOGGER)) }
    }
}
