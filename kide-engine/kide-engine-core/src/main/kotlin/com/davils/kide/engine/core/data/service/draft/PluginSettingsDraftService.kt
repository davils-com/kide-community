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

package com.davils.kide.engine.core.data.service.draft

import com.davils.kide.engine.core.data.dto.plugin.PluginSettingsRecord
import com.davils.kide.engine.core.data.source.plugin.PluginSettingsSource
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue

internal class PluginSettingsDraftService<T>(private val source: PluginSettingsSource<T>, draft: DraftService) :
    PluginSettingsSource<T>,
    Service {
    private val drafted: DraftedRecords<PluginSettingsRecord<T>> =
        DraftedRecords(stored = source.records, draft = draft)

    override val records: LiveValue<PluginSettingsRecord<T>> = drafted.records

    override suspend fun write(field: String, change: (T) -> T): Boolean =
        drafted.write(name = field, save = { source.write(field = field, change = change) }) { record ->
            record.copy(values = change(record.values))
        }
}
