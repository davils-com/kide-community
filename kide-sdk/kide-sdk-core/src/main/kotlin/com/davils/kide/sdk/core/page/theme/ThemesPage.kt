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

package com.davils.kide.sdk.core.page.theme

import com.davils.kide.sdk.core.page.Page
import com.davils.kiro.ui.core.scheme.ColorScheme

/**
 * The page with the themes in the settings.
 *
 * What a plugin changes here waits like a change of the user until the user applies it, and a value the administrator
 * decided stays as it is. A plugin that brings a theme of its own adds it with `theme` instead.
 *
 * @since 1.0.0
 */
public interface ThemesPage : Page<ThemesPageState> {
    /**
     * Chooses a theme for the appearance it is made for.
     *
     * @param id the id of the theme; one that is not there changes nothing.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun choose(id: String)

    /**
     * Creates a theme of the user.
     *
     * @param scheme its name and its colors.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun create(scheme: ColorScheme)

    /**
     * Changes a theme of the user.
     *
     * @param id the id of the theme; one that is not the user's changes nothing.
     * @param scheme its new name and its new colors.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun change(id: String, scheme: ColorScheme)

    /**
     * Deletes a theme of the user.
     *
     * @param id the id of the theme; one that is not the user's changes nothing.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun remove(id: String)
}
