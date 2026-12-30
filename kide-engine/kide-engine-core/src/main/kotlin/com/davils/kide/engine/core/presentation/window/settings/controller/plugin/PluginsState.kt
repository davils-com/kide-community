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

package com.davils.kide.engine.core.presentation.window.settings.controller.plugin

import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.PluginOverview
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.UnsignedPlugins
import com.davils.kiro.application.core.controller.ControllerState

internal data class PluginsState(
    val overview: PluginOverview,
    val offer: PluginOffer? = null,
    val leaving: InstalledPlugin? = null,
    val refusal: Refusal? = null,
    val isBusy: Boolean = false,
    val isAsking: Boolean = false,
) : ControllerState {
    val plugins: List<InstalledPlugin> get() = overview.plugins

    val isSafeMode: Boolean get() = overview.isSafeMode

    val unsigned: UnsignedPlugins get() = overview.unsigned
}
