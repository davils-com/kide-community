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

package com.davils.kide.engine.core.app.module

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostState
import com.davils.kide.engine.core.app.EngineOptions
import com.davils.kide.engine.core.app.addon.EnginePoints
import com.davils.kide.engine.core.app.addon.plugin.PluginPages
import com.davils.kide.engine.core.app.addon.plugin.PluginSettingsPages
import com.davils.kide.engine.core.app.addon.plugin.contributionsOf
import com.davils.kide.engine.core.app.module.sample.PluginSamples
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.mock.plugin.PluginStateMock
import com.davils.kide.engine.core.data.mock.plugin.SecretMock
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.service.plugin.PluginLog
import com.davils.kide.engine.core.data.service.plugin.PluginRegister
import com.davils.kide.engine.core.data.service.plugin.PluginSecrets
import com.davils.kide.engine.core.data.service.plugin.PluginService
import com.davils.kide.engine.core.data.service.plugin.PluginStates
import com.davils.kide.engine.core.data.service.plugin.PluginStore
import com.davils.kide.engine.core.data.service.plugin.pluginsConfiguration
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.infrastructure.archive.PublisherVerifier
import com.davils.kide.engine.core.infrastructure.archive.loaderOf
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kide.sdk.core.state.StateFiles
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.core.kontext.Profiles
import com.davils.kontext.core.Module
import com.davils.kontext.core.Qualifier
import com.davils.kontext.core.definition.ModuleBuilder
import com.davils.kontext.core.definition.bind
import com.davils.kontext.core.definition.singleOf
import com.davils.kontext.core.module
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.flow.first

internal val pluginModule: Module = module("kide.plugins") {
    variant(Profiles.LIVE) {
        installedPlugins()
        single<StateFiles> { PluginStates(files = get(), scope = coroutineScope, faults = get()) }
    }
    variant(Profiles.MOCK) {
        single<Secrets> { SecretMock() }
        single<PluginSource> {
            PluginMock(plugins = PluginSamples.records, isSafeMode = get<EngineOptions>().isSafeMode)
        }
        single<StateFiles> { PluginStateMock() }
    }
    single { PluginRepository(get()) }
    single {
        val injections = get<EnginePoints>().injections
        contributionsOf(injections = injections.values, overview = get<PluginRepository>().overview)
    }
    singleOf(::PluginPages)
    singleOf(::PluginSettingsPages)
}

private fun ModuleBuilder.installedPlugins() {
    singleOf(::PluginSecrets).bind<Secrets>()
    singleAsync(eager = true) { get<Configs>().await(pluginsConfiguration) }
    single { PluginRegister(config = get(), isUnsignedRequested = get<EngineOptions>().isUnsignedAllowed) }
    single { PublisherVerifier(trust = get<PluginRegister>(), events = get<Host>().events) }
    single {
        PluginService(
            loader = loaderOf(host = get(), verifier = get<PublisherVerifier>()),
            verifier = get(),
            store = PluginStore(files = get(), secrets = get()),
            register = get(),
            log = PluginLog(get<Logger>().child("plugins")),
            isSafeMode = get<EngineOptions>().isSafeMode,
        )
    }.bind<PluginSource>()
    single(Qualifier("kide.plugins.events")) {
        val service = get<PluginService>()
        val events = get<Host>().events
        Follower { service.follow(events) }
    }
    single(Qualifier("kide.plugins.start")) {
        val service = get<PluginService>()
        val state = get<Host>().state
        Follower {
            val _ = state.first { found -> found == HostState.Running }
            service.start()
        }
    }
}
