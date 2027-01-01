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

package com.davils.kide.sdk.core.state

import com.davils.kaddon.core.addon.AddonId
import com.davils.konfig.core.ConfigDefinition

/**
 * Keeps what plugins remember. Kide offers it; a plugin uses [ProjectState] instead.
 *
 * @since 1.0.0
 */
public interface StateFiles {
    /**
     * Returns the files of a plugin for one definition.
     *
     * @param T what the files hold.
     * @param plugin the plugin.
     * @param definition what the files hold.
     * @return the files, one for each project.
     * @since 1.0.0
     */
    public fun <T> of(plugin: AddonId, definition: ConfigDefinition<T>): ProjectState<T>

    /**
     * The addon that offers the files.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the addon whose value is the [StateFiles].
         *
         * @since 1.0.0
         */
        public const val ADDON: String = "com.davils.kide.states"
    }
}
