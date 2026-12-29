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

import com.davils.kide.engine.core.data.mapper.plugin.PluginSettingsMapper
import com.davils.kide.engine.core.data.source.plugin.PluginSettingsSource
import com.davils.kide.engine.core.domain.model.plugin.PluginSettings
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.map

internal class PluginSettingsRepository<T>(
    source: PluginSettingsSource<T>,
    mapper: PluginSettingsMapper<T> = PluginSettingsMapper(),
) : Repository<PluginSettingsSource<T>>(source) {
    val settings: LiveValue<PluginSettings<T>> = source.records.map(mapper::toDomain)

    suspend fun change(field: String, transform: (T) -> T): Boolean = source.write(field = field, change = transform)
}
