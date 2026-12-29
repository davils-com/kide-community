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

package com.davils.kide.engine.core.app.addon.plugin

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.service.plugin.PluginLog
import com.davils.kide.engine.core.data.service.plugin.PluginRegister
import com.davils.kide.engine.core.data.service.plugin.PluginService
import com.davils.kide.engine.core.data.service.plugin.PluginStore
import com.davils.kide.engine.core.data.service.plugin.pluginsConfiguration
import com.davils.kide.engine.core.infrastructure.SharedHttp
import com.davils.kide.engine.core.infrastructure.archive.PublisherVerifier
import com.davils.kide.engine.core.infrastructure.archive.loaderOf
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val ID: String = "com.davils.kide.plugins"

internal typealias PluginsAddon = Addon<UnconfiguredBuilder, Unconfigured, PluginRepository>

internal fun pluginsAddon(host: Deferred<Host>, http: SharedHttp, options: PluginOptions): PluginsAddon =
    createAddon(id = ID) {
        val configs = requires(Config)
        val files = requires(FileSystem)
        start {
            val running = host.await()
            val config = configs.get().await(pluginsConfiguration)
            val register = PluginRegister(config = config, isUnsignedRequested = options.isUnsignedAllowed)
            val verifier = PublisherVerifier(trust = register, events = events)
            val service = PluginService(
                loader = loaderOf(running, verifier),
                verifier = verifier,
                store = PluginStore(files.get()),
                register = register,
                log = PluginLog(logger),
                isSafeMode = options.isSafeMode,
            )
            scope.launch { service.follow(running.events) }
            scope.launch {
                val _ = running.state.first { state -> state == HostState.Running }
                service.start()
            }
            PluginRepository(service)
        }
        stop { _ -> http.release() }
    }
