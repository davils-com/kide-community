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

package com.davils.kide.sdk.core

import com.davils.kaddon.core.service.HostService
import com.davils.kaddon.core.service.hostService
import io.ktor.client.HttpClient

/**
 * The services the engine offers to the plugins. A plugin reaches them through its scope, such as
 * [com.davils.kide.sdk.core.plugin.PluginScope.http]; an engine or a test host provides them.
 *
 * @since 1.0.0
 */
public object Services {
    /**
     * The one HTTP client of Kide. Its engine must be handed to it as an instance, so that no plugin can close it.
     *
     * @since 1.0.0
     */
    public val HTTP: HostService<HttpClient> = hostService(name = "kide.http", capability = Capabilities.HTTP)
}
