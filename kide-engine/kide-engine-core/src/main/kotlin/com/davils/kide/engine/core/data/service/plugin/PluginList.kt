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

import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class PluginList {
    private val known: MutableStateFlow<List<PluginRecord>> = MutableStateFlow(emptyList())

    val records: StateFlow<List<PluginRecord>> = known.asStateFlow()

    fun find(id: String): PluginRecord? = known.value.find { record -> record.id == id }

    fun show(record: PluginRecord) {
        known.update { records ->
            val others = records.filterNot { found -> found.id == record.id }
            (others + record).sortedBy { found -> found.name.lowercase() }
        }
    }

    fun hide(id: String) {
        known.update { records -> records.filterNot { record -> record.id == id } }
    }

    fun crash(id: String) {
        known.update { records ->
            records.map { record ->
                val crashed = record.copy(fault = PluginFault(FaultKind.Crashed))
                crashed.takeIf { record.id == id } ?: record
            }
        }
    }

    fun retain(id: String) {
        find(id)?.let { record -> show(record.copy(isRetained = true)) }
    }
}
