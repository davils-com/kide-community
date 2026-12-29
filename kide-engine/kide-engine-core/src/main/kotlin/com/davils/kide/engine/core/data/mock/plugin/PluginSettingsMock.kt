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

package com.davils.kide.engine.core.data.mock.plugin

import com.davils.kide.engine.core.data.dto.plugin.PluginSettingsRecord
import com.davils.kide.engine.core.data.source.plugin.PluginSettingsSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class PluginSettingsMock<T>(record: PluginSettingsRecord<T>, private val isWritable: Boolean = true) :
    PluginSettingsSource<T>,
    Mock {
    private val kept: MutableStateFlow<PluginSettingsRecord<T>> = MutableStateFlow(record)

    override val records: LiveValue<PluginSettingsRecord<T>> = kept.asLiveValue()

    override suspend fun write(field: String, change: (T) -> T): Boolean {
        if (isWritable) kept.update { record -> record.copy(values = change(record.values)) }
        return isWritable
    }
}
