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
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.desktop.testing.TestTray
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.application.testing.testNavigation
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.bytestring.encodeToByteString
import java.nio.file.Path
import com.davils.katalog.core.path.Path as StoragePath

internal class PluginHost private constructor(
    val navigation: TestNavigation,
    private val id: AddonId,
    private val scope: CoroutineScope,
) {
    val tray: TestTray
        get() {
            val extensions = part(CollectedTray)
            val session = TestSession(navigation = navigation, scope = scope)
            val entries = extensions.values.value.map { extension -> extension.value }
            return TestTray(session = session, entries = entries)
        }

    private fun <T : Any> part(addon: Addon<*, *, T>): T {
        val found = navigation.host.addons.find(addon)
        return checkNotNull(found) { "The host runs without ${addon.id}" }
    }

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
        ): Pair<PluginHost, S> {
            val addon = plugin.addon()
            val navigation = navigationOf(scope = scope, root = root)
            val host = PluginHost(navigation = navigation, id = addon.id, scope = scope)
            settings?.let { text -> host.configure(text) }
            return host to host.load(addon)
        }

        private suspend fun navigationOf(scope: CoroutineScope, root: Path): TestNavigation = testNavigation(
            scope = scope,
            host = {
                install(FileSystem) { directories { portableRoot = HostPath.parse("$root") } }
                install(Shortcuts)
                install(Config)
                install(CollectedSettings)
                install(CollectedTray)
            },
        ) {
            windows(MainWindow)
            destinations(Start)
        }
    }
}
