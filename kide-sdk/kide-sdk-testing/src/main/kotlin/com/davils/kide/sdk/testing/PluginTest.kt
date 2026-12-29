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

import com.davils.kide.sdk.testing.internal.PluginHost
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.testing.TestNavigation
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.request.HttpRequestData

/**
 * A plugin that runs in a test, see [testPlugin].
 *
 * @since 1.0.0
 */
public class PluginTest<S : Any> internal constructor(
    private val host: PluginHost,
    private val engine: MockEngine,
    state: S,
) {
    /**
     * What the plugin created in its `start`.
     *
     * @since 1.0.0
     */
    public val state: S = state

    /**
     * The requests the plugin made so far, in order.
     *
     * @since 1.0.0
     */
    public val requests: List<HttpRequestData> get() = engine.requestHistory

    /**
     * The windows and the pages, for a test that needs more than [open].
     *
     * @since 1.0.0
     */
    public val navigation: TestNavigation get() = host.navigation

    /**
     * Opens the page of [route] in the main window.
     *
     * @param route the route.
     * @return whether there is such a page.
     * @since 1.0.0
     */
    public suspend fun open(route: Route): Boolean = host.open(route)

    /**
     * Unloads the plugin as Kide does when it is switched off.
     *
     * @return whether nothing of the plugin was left behind.
     * @since 1.0.0
     */
    public suspend fun unload(): Boolean = host.unload()
}
