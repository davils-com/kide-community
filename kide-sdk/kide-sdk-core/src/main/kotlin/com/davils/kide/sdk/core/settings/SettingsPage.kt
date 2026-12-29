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
import com.davils.kiro.translation.core.message.Message
import com.davils.konfig.core.ConfigDefinition

/**
 * The settings of a plugin and how the user changes them.
 *
 * @param T the class of the settings.
 * @property plugin the id of the plugin.
 * @property definition the definition of the settings.
 * @property title the title of the page.
 * @param fields the fields of the page.
 * @since 1.0.0
 */
public class SettingsPage<T> internal constructor(
    public val plugin: AddonId,
    public val definition: ConfigDefinition<T>,
    public val title: Message,
    fields: List<SettingsField<T>>,
) {
    /**
     * The fields of the page, in the order they are shown.
     *
     * @since 1.0.0
     */
    public val fields: List<SettingsField<T>> = buildList { addAll(fields) }

    override fun toString(): String = "SettingsPage($plugin, fields=${fields.size})"
}
