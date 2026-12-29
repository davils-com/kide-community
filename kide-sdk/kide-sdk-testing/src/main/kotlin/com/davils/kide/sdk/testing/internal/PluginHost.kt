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
import com.davils.kaddon.core.service.Capability
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.write
import com.davils.katalog.directories.HostPath
import com.davils.kide.sdk.core.Capabilities
import com.davils.kide.sdk.core.Services
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.application.testing.testNavigation
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.bytestring.encodeToByteString
import java.nio.file.Path
import com.davils.katalog.core.path.Path as StoragePath

private val GRANTED: Set<Capability> = setOf(Capabilities.HTTP, Capabilities.FILES)

internal class PluginHost private constructor(val navigation: TestNavigation, private val id: AddonId) {
    suspend fun open(route: Route): Boolean {
        val window = navigation.awaitWindow(MainWindow)
        return window.pages.navigate(route).isSuccess
    }

    suspend fun unload(): Boolean {
        val unloaded = navigation.host.unload(id)
        return unloaded.getOrNull()?.isClean == true
    }

    suspend fun stop() {
        val _ = navigation.stop()
    }

    private suspend fun configure(settings: String) {
        val files = checkNotNull(navigation.host.addons.find(FileSystem)) { "The host has no files" }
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
            client: HttpClient,
            plugin: Plugin<S>,
            settings: String?,
        ): Pair<PluginHost, S> {
            val addon = plugin.addon()
            val host = PluginHost(navigation = navigationOf(scope = scope, root = root, client = client), id = addon.id)
            settings?.let { text -> host.configure(text) }
            return host to host.load(addon)
        }

        private suspend fun navigationOf(scope: CoroutineScope, root: Path, client: HttpClient): TestNavigation =
            testNavigation(
                scope = scope,
                host = {
                    grants { _, capability -> capability in GRANTED }
                    service(Services.HTTP, client)
                    install(FileSystem) { directories { portableRoot = HostPath.parse("$root") } }
                    install(Shortcuts)
                    install(Config)
                    install(CollectedSettings)
                },
            ) {
                windows(MainWindow)
                destinations(Start)
            }
    }
}
