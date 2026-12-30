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

package com.davils.kide.engine.core.presentation.window.settings

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginSettingsController
import com.davils.kide.engine.core.presentation.window.settings.page.PluginSettingsPage
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.settings.SettingsRoute
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.translation.core.message.Message

internal fun pluginSettingsDestination(
    titleOf: (AddonId) -> Message?,
    create: (EntryContext<SettingsRoute>) -> PluginSettingsController<*>,
): Destination<SettingsRoute, PluginSettingsController<*>> =
    destination(id = "settings.plugin", path = "settings/plugins/{plugin}") {
        val plugin = parameter(name = "plugin", type = ParameterTypes.Text)
        encode { route -> this[plugin] = route.plugin.value }
        decode { SettingsRoute(AddonId(this[plugin])) }
        title { route -> titleOf(route.plugin) ?: EngineTexts.settings.plugins.title }
        controller { context -> create(context) }
        content { controller -> PluginSettingsPage(controller) }
    }
