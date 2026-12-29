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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kide.engine.core.data.dto.plugin.PluginSettingsRecord
import com.davils.kide.engine.core.data.source.plugin.PluginSettingsSource
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.kide.sdk.core.settings.SettingsPage
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.konfig.store.Config

internal class PluginSettingsService<T>(
    private val page: SettingsPage<T>,
    private val config: Config<T>,
    private val icon: PluginIcon?,
) : PluginSettingsSource<T>,
    Service {
    override val records: LiveValue<PluginSettingsRecord<T>> = config.value.asLiveValue().map(::recordOf)

    override suspend fun write(field: String, change: (T) -> T): Boolean {
        val result = config.update(transform = change)
        return result.isSaved
    }

    private fun recordOf(values: T): PluginSettingsRecord<T> = PluginSettingsRecord(
        title = page.title,
        icon = icon,
        fields = page.fields,
        values = values,
        enforced = enforced(),
    )

    private fun enforced(): Set<String> {
        val names = page.fields.map { field -> field.name }
        return names.filterTo(mutableSetOf()) { name -> config.isEnforced(JsonPointer.of(name)) }
    }
}
