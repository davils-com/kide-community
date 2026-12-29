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

package com.davils.kide.sdk.core.plugin

import com.davils.kaddon.core.addon.Dependency
import com.davils.kiro.application.addon.config.Configs
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.Config

/**
 * The settings of a plugin, which its description declares and its start reads.
 *
 * @param T the class of the settings.
 * @property definition the definition of the settings.
 * @since 1.0.0
 */
public class PluginSettings<T> internal constructor(
    public val definition: ConfigDefinition<T>,
    private val configs: Dependency<Configs>,
) {
    /**
     * Returns the settings: their value, which follows every change of the user, of the file and of the policy, and
     * the way to change them.
     *
     * @return the settings, open until the plugin is unloaded.
     * @throws IllegalStateException if the plugin does not start yet.
     * @since 1.0.0
     */
    public suspend fun get(): Config<T> = configs.get().await(definition)

    override fun toString(): String = "PluginSettings(${definition.id})"
}
