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
import com.davils.kide.engine.core.app.addon.plugin.PluginOptions
import com.davils.kide.engine.core.app.addon.plugin.pluginsAddon
import com.davils.kide.engine.core.app.addon.settings.settingsAddon
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.infrastructure.SharedHttp
import com.davils.kide.sdk.core.Capabilities
import com.davils.kide.sdk.core.Services
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.FileSystemBuilder
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.process.ProcessBuilder
import kotlinx.coroutines.Deferred

private val GRANTED: Set<Capability> = setOf(Capabilities.HTTP, Capabilities.FILES)

internal fun HostBuilder.engineAddons(
    host: Deferred<Host>,
    options: PluginOptions = PluginOptions(),
    process: ProcessBuilder.() -> Unit = {},
    files: FileSystemBuilder.() -> Unit = {},
    places: StorageDirectories = directories { application = Product.ID },
) {
    val http = SharedHttp()
    service(Services.HTTP, http.client)
    grants { _, capability -> capability in GRANTED }
    logging()
    install(Process) { process() }
    install(FileSystem) { files() }
    config()
    translation()
    shortcuts()
    val plugins = pluginsAddon(host = host, http = http, options = options)
    val settings = settingsAddon(directories = places, plugins = plugins)
    navigation(settings)
    install(plugins)
    install(settings)
    install(mainWindowAddon(host))
    desktop()
}
