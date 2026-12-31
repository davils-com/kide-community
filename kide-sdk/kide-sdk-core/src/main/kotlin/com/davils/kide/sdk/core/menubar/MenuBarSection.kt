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

package com.davils.kide.sdk.core.menubar

/**
 * A place in the menus of Kide a plugin can add to with
 * [menuBar][com.davils.kide.sdk.core.plugin.PluginBuilder.menuBar]. The entries of Kide come first in each of them,
 * then those of the plugins in the order of their ids.
 *
 * @property menu the id of the menu the section is in.
 * @property id the id of the section.
 * @since 1.0.0
 */
public enum class MenuBarSection(public val menu: String, public val id: String) {
    /**
     * Creates, opens and closes projects, in the menu "File".
     *
     * @since 1.0.0
     */
    FileProjects(menu = "file", id = "file.projects"),

    /**
     * Opens the settings, in the menu "File".
     *
     * @since 1.0.0
     */
    FileSettings(menu = "file", id = "file.settings"),

    /**
     * Takes back and repeats what was typed, in the menu "Edit".
     *
     * @since 1.0.0
     */
    EditHistory(menu = "edit", id = "edit.history"),

    /**
     * Cuts, copies and pastes, in the menu "Edit".
     *
     * @since 1.0.0
     */
    EditClipboard(menu = "edit", id = "edit.clipboard"),

    /**
     * Selects and finds, in the menu "Edit".
     *
     * @since 1.0.0
     */
    EditSelection(menu = "edit", id = "edit.selection"),

    /**
     * Says how the window looks, in the menu "View".
     *
     * @since 1.0.0
     */
    ViewLayout(menu = "view", id = "view.layout"),

    /**
     * Shows and hides tool windows and pages, in the menu "View".
     *
     * @since 1.0.0
     */
    ViewTools(menu = "view", id = "view.tools"),

    /**
     * Goes back and forward, in the menu "Navigate".
     *
     * @since 1.0.0
     */
    NavigateHistory(menu = "navigate", id = "navigate.history"),

    /**
     * Goes from tab to tab, in the menu "Navigate".
     *
     * @since 1.0.0
     */
    NavigateTabs(menu = "navigate", id = "navigate.tabs"),

    /**
     * Closes, splits and moves tabs, in the menu "Window".
     *
     * @since 1.0.0
     */
    WindowTabs(menu = "window", id = "window.tabs"),

    /**
     * Shows the windows of the open projects, in the menu "Window".
     *
     * @since 1.0.0
     */
    WindowProjects(menu = "window", id = "window.projects"),

    /**
     * Helps when something does not work, in the menu "Help".
     *
     * @since 1.0.0
     */
    HelpSupport(menu = "help", id = "help.support"),

    /**
     * Tells about Kide, in the menu "Help".
     *
     * @since 1.0.0
     */
    HelpAbout(menu = "help", id = "help.about"),
    ;

    /**
     * Holds what belongs to no menu of Kide.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the part of the menu bar that holds the menus of the plugins, between "Navigate" and "Window".
         *
         * @since 1.0.0
         */
        public const val MENUS: String = "plugins"
    }
}
