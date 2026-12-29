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
import com.davils.kide.sdk.testing.internal.PluginHost
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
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
 * testPlugin(PingPlugin(), http = { respond("pong") }) {
 *     state.check()
 *     requests.size shouldBe 1
 * }
 * ```
 *
 * The plugin reads its `META-INF/kide/plugin.yaml` from the resources of the project, gets the capabilities named there
 * as in Kide, and keeps its files in a directory that is deleted afterwards. No request leaves the process.
 *
 * @param S what the plugin creates in its `start`.
 * @param plugin the plugin.
 * @param http answers the requests of the plugin; with 404 by default.
 * @param settings the settings of the plugin as YAML, or `null` for its defaults.
 * @param dispatcher what the plugin and [block] run on.
 * @param block the test.
 * @throws IllegalStateException if the plugin does not start.
 * @since 1.0.0
 */
@OptIn(ExperimentalPathApi::class)
public suspend fun <S : Any> testPlugin(
    plugin: Plugin<S>,
    http: MockRequestHandler = { _ -> respondError(HttpStatusCode.NotFound) },
    settings: String? = null,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend PluginTest<S>.() -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val root = createTempDirectory("kide-plugin")
    try {
        withContext(dispatcher) {
            MockEngine(http).use { engine ->
                HttpClient(engine).use { client ->
                    val (host, state) = PluginHost.started(
                        scope = scope,
                        root = root,
                        client = client,
                        plugin = plugin,
                        settings = settings,
                    )
                    val test = PluginTest(host = host, engine = engine, state = state)
                    test.block()
                    host.stop()
                }
            }
        }
    } finally {
        scope.cancel()
        root.deleteRecursively()
    }
}
