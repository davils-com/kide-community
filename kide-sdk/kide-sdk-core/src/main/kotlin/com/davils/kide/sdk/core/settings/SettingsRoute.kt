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

package com.davils.kide.sdk.core.settings

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.navigation.route.Route

/**
 * Opens the settings of a plugin in the settings window.
 *
 * @property plugin the id of the plugin.
 * @since 1.0.0
 */
public class SettingsRoute(public val plugin: AddonId) : Route {
    override fun equals(other: Any?): Boolean = other is SettingsRoute && other.plugin == plugin

    override fun hashCode(): Int = plugin.hashCode()

    override fun toString(): String = "SettingsRoute($plugin)"
}
