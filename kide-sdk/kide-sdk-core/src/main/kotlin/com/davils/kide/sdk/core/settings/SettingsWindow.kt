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
import com.davils.kide.sdk.core.plugin.PluginScope
import com.davils.kiro.application.addon.navigation.route.Route

/**
 * Opens the window with the settings of Kide. A plugin calls [openSettings] instead.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public fun interface SettingsWindow {
    /**
     * Opens the settings on a page, or brings them to the front and goes there.
     *
     * @param route the route of the page.
     * @return whether the page shows.
     * @since 1.0.0
     */
    public suspend fun open(route: Route): Boolean

    /**
     * The addon that offers the window.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the addon whose value is the [SettingsWindow].
         *
         * @since 1.0.0
         */
        public const val ADDON: String = "com.davils.kide.settings"
    }
}

/**
 * Opens the settings of Kide on a page of the plugin, such as one it added to the menu of the settings. Settings that
 * are open already come to the front; if something there is not applied yet, Kide asks first.
 *
 * @param route the route of the page.
 * @return whether the page shows; `false` in `testPlugin`, which has no window for the settings.
 * @since 1.0.0
 */
public suspend fun PluginScope.openSettings(route: Route): Boolean {
    val settings = plugins.find(AddonId(SettingsWindow.ADDON), SettingsWindow::class) ?: return false
    return settings.open(route)
}
