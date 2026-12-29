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

package com.davils.kide.sdk.core.settings.topic

import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.translation.core.message.Message

/**
 * A topic of the settings, which becomes a dropdown in their menu as soon as two pages belong to it. While it has one
 * page only, the page stands in the menu without it.
 *
 * Plugins that name a topic with the same [id] share its dropdown; the first one gives its title and its icon.
 *
 * @property id the id of the topic, a dotted name in lower case such as `com.acme.databases`.
 * @property title the title of the dropdown.
 * @property icon the icon of the dropdown.
 * @since 1.0.0
 */
public class SettingsTopic(
    public val id: String,
    public val title: Message,
    public val icon: IconKey = IconKey("folder"),
) {
    override fun equals(other: Any?): Boolean = other is SettingsTopic && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SettingsTopic($id)"

    private fun values(): List<Any> = listOf(id, title, icon)

    /**
     * The topics of Kide.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The topic every page of a plugin belongs to.
         *
         * @since 1.0.0
         */
        public val Plugins: SettingsTopic =
            SettingsTopic(id = "plugins", title = Message.of("Plugins"), icon = IconKey("puzzle"))
    }
}
