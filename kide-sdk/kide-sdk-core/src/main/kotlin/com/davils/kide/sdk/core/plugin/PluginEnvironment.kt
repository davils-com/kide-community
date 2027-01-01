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

import com.davils.kide.sdk.core.service.HostSystem
import com.davils.kide.sdk.core.service.ServiceMode
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.service.ServicesBuilder

/**
 * What a host other than Kide tells the plugins it loads, such as `testPlugin`. Kide offers none, and its plugins run
 * with their live services.
 *
 * @property mode the variant of the services.
 * @property replacements describes services that take the place of those of the plugin and of Kide.
 * @property onServices gets the services of a plugin before it starts.
 * @property system the operating system whose variant of the services the plugin gets.
 * @since 1.0.0
 */
public class PluginEnvironment(
    public val mode: ServiceMode = ServiceMode.Live,
    public val replacements: ServicesBuilder.() -> Unit = {},
    public val onServices: (services: Services) -> Unit = {},
    public val system: HostSystem = HostSystem.current,
) {
    override fun toString(): String = "PluginEnvironment($mode)"

    /**
     * The addon that offers the environment.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the addon whose value is the [PluginEnvironment].
         *
         * @since 1.0.0
         */
        public const val ADDON: String = "com.davils.kide.environment"
    }
}
