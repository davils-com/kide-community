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

import com.davils.kiro.application.addon.navigation.menu.MenuBuilder

private const val TOGETHER: Int = 2

/**
 * Adds entries that belong to a topic. They stand in a dropdown with the title of the topic once there are two of them,
 * also from different plugins, and directly in the menu before that. A topic can lie in another one.
 *
 * @param topic the topic.
 * @param block describes the entries.
 * @since 1.0.0
 */
public fun MenuBuilder.topic(topic: SettingsTopic, block: MenuBuilder.() -> Unit) {
    group(
        label = topic.title,
        icon = topic.icon,
        id = topic.id,
        minimum = TOGETHER,
        block = block,
    )
}

internal fun MenuBuilder.topics(topics: List<SettingsTopic>, block: MenuBuilder.() -> Unit) {
    if (topics.isEmpty()) return block()
    topic(topics.first()) { topics(topics = topics.drop(1), block = block) }
}
