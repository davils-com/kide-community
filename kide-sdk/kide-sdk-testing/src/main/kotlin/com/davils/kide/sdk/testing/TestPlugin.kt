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

import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.service.HostSystem
import com.davils.kide.sdk.core.service.ServiceMode
import com.davils.kide.sdk.core.service.ServicesBuilder
import com.davils.kide.sdk.testing.internal.CollectedServices
import com.davils.kide.sdk.testing.internal.PluginHost
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.createTempDirectory
import kotlin.io.path.deleteRecursively

/**
 * Loads [plugin] into a host that offers what Kide offers, runs [block] and takes the plugin back.
 *
 * ```
 * testPlugin(HelloPlugin(), settings = "name: Ada") {
 *     state.greet() shouldBe "Hello Ada"
 *     open(HelloRoute) shouldBe true
 * }
 * ```
 *
 * A plugin that describes its services runs with those for a test, or with single ones replaced:
 *
 * ```
 * testPlugin(GitPlugin(), mode = ServiceMode.Mock, replacements = { single<Clock> { StoppedClock } }) {
 *     services.service<Git>().branch shouldBe "main"
 * }
 * ```
 *
 * The plugin reads its `META-INF/kide/plugin.yaml` from the resources of the project, gets the capabilities named there
 * as in Kide, and keeps its files in a directory that is deleted afterwards.
 *
 * @param S what the plugin creates in its `start`.
 * @param plugin the plugin.
 * @param settings the settings of the plugin as YAML, or `null` for its defaults.
 * @param mode the variant of its services: [ServiceMode.Mock] runs it without the outside world.
 * @param replacements describes services that take the place of those of the plugin and of Kide, by their type and
 *   name.
 * @param system the operating system whose variant of the services it gets.
 * @param dispatcher what the plugin and [block] run on.
 * @param block the test.
 * @throws IllegalStateException if the plugin does not start.
 * @since 1.0.0
 */
@OptIn(ExperimentalPathApi::class)
public suspend fun <S : Any> testPlugin(
    plugin: Plugin<S>,
    settings: String? = null,
    mode: ServiceMode = ServiceMode.Live,
    replacements: ServicesBuilder.() -> Unit = {},
    system: HostSystem = HostSystem.current,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend PluginTest<S>.() -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val root = createTempDirectory("kide-plugin")
    try {
        withContext(dispatcher) {
            val (host, state) = PluginHost.started(
                scope = scope,
                root = root,
                plugin = plugin,
                settings = settings,
                services = CollectedServices(mode = mode, system = system, replacements = replacements),
            )
            val test = PluginTest(host = host, state = state)
            test.block()
            host.stop()
        }
    } finally {
        scope.cancel()
        root.deleteRecursively()
    }
}
