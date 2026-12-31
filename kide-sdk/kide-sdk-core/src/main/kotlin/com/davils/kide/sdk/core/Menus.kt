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

import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menuKey

/**
 * The menus of Kide a plugin adds its entries to.
 *
 * @since 1.0.0
 */
public object Menus {
    /**
     * The menu of every window that shows a project.
     *
     * @since 1.0.0
     */
    public val Main: MenuKey = menuKey(id = "main")

    /**
     * The menu of the window with the projects, which Kide shows while no project is open. It appears once the setup at
     * the first start is done.
     *
     * @since 1.0.0
     */
    public val Start: MenuKey = menuKey(id = "start")

    /**
     * The menu of the settings window.
     *
     * @since 1.0.0
     */
    public val Settings: MenuKey = menuKey(id = "settings")

    /**
     * The menu bar: that of the system on macOS, and the one in the title bar of every window with a project elsewhere.
     * A plugin adds to it with [menuBar][com.davils.kide.sdk.core.plugin.PluginBuilder.menuBar], which knows the state
     * of the plugin and the project of the window.
     *
     * @since 1.0.0
     */
    public val Bar: MenuKey = menuKey(id = "bar")
}
