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

package com.davils.kide.sdk.core.plugin

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonEntry
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.sdk.core.plugin.internal.manifestOf

/**
 * A plugin of Kide: the class its `META-INF/kide/plugin.yaml` names as `entry`.
 *
 * ```kotlin
 * public class PingPlugin : Plugin<Ping>({
 *     start { Ping(http = http, scope = scope) }
 *     stop { ping -> ping.close() }
 *
 *     val page = page(PingRoute, id = "ping", title = PingTexts.title) { ping -> PingPage(ping) }
 *     menu(Menus.Main) { item(page, icon = IconKey("activity")) }
 * })
 * ```
 *
 * A subclass is public and has a constructor without parameters. Kide creates it once each time it loads the plugin.
 * The id, the version and the capabilities come from the manifest and are not repeated in code.
 *
 * @param S the state of the plugin: one object that lives from its start until it is unloaded and that every page,
 *   shortcut and other plugin gets. Use [Unit] for a plugin without state.
 * @param describe describes the plugin.
 * @since 1.0.0
 */
public open class Plugin<S : Any> protected constructor(private val describe: PluginBuilder<S>.() -> Unit) :
    AddonEntry {
    /**
     * Describes the plugin to Kaddon.
     *
     * @return the addon with the id of the manifest.
     * @throws IllegalStateException if the plugin has no valid manifest or declares no start.
     * @since 1.0.0
     */
    final override fun addon(): Addon<*, *, *> {
        val loader = javaClass.classLoader
        val manifest = manifestOf(loader)
        return createAddon<Any>(id = manifest.id.value) {
            val builder = PluginBuilder<S>(setup = this, manifest = manifest, loader = loader)
            builder.describe()
            builder.complete()
        }
    }
}
