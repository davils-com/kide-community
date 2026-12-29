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

package com.davils.kide.engine.core.presentation.settings

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.engine.core.data.repository.plugin.PluginSettingsRepository
import com.davils.kide.engine.core.presentation.settings.controller.plugin.PluginSettingsController
import com.davils.kide.engine.core.presentation.settings.page.PluginSettingsPage
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.settings.SettingsRoute
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import kotlinx.coroutines.CoroutineScope

internal fun pluginSettingsDestination(
    repository: (AddonId) -> PluginSettingsRepository<*>?,
): Destination<SettingsRoute, PluginSettingsController<*>> =
    destination(id = "settings.plugin", path = "settings/plugins/{plugin}") {
        val plugin = parameter(name = "plugin", type = ParameterTypes.Text)
        encode { route -> this[plugin] = route.plugin.value }
        decode { SettingsRoute(AddonId(this[plugin])) }
        title { route -> repository(route.plugin)?.title ?: EngineTexts.settings.plugins.title }
        controller { context ->
            val found = checkNotNull(repository(context.route.plugin)) { "The plugin has no settings" }
            controllerOf(found, context.scope)
        }
        content { controller -> PluginSettingsPage(controller) }
    }

private fun <T> controllerOf(
    repository: PluginSettingsRepository<T>,
    scope: CoroutineScope,
): PluginSettingsController<T> = PluginSettingsController(repository = repository, scope = scope)
