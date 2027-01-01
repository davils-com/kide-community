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
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.sdk.core.plugin.PluginEnvironment
import com.davils.kide.sdk.core.service.HostSystem
import com.davils.kide.sdk.core.service.ServiceMode
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.service.ServicesBuilder
import java.util.concurrent.atomic.AtomicReference

internal class CollectedServices(
    mode: ServiceMode,
    system: HostSystem,
    replacements: ServicesBuilder.() -> Unit,
) {
    private val told: AtomicReference<Services?> = AtomicReference()

    private val environment: PluginEnvironment =
        PluginEnvironment(mode = mode, system = system, replacements = replacements, onServices = told::set)

    val addon: Addon<UnconfiguredBuilder, Unconfigured, PluginEnvironment> =
        createAddon(id = PluginEnvironment.ADDON) { start { environment } }

    val found: Services get() = checkNotNull(told.get()) { "The plugin has not started" }
}
