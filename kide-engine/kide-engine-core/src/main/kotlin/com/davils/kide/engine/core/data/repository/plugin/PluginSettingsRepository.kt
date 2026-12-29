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

package com.davils.kide.engine.core.data.repository.plugin

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.kide.sdk.core.settings.SettingsField
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kiro.translation.core.message.Message
import com.davils.konfig.store.Config
import kotlinx.coroutines.flow.Flow

internal class PluginSettingsRepository<T>(
    private val page: SettingsPage<T>,
    private val config: Config<T>,
    val icon: PluginIcon?,
) {
    val title: Message get() = page.title

    val fields: List<SettingsField<T>> get() = page.fields

    val changes: Flow<T> get() = config.value

    fun current(): T = config.value.value

    fun enforced(): Set<String> {
        val names = page.fields.map { field -> field.name }
        return names.filterTo(mutableSetOf()) { name -> config.isEnforced(JsonPointer.of(name)) }
    }

    suspend fun change(transform: (T) -> T): Boolean {
        val result = config.update(transform = transform)
        return result.isSaved
    }
}
