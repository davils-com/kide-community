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

import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.UnsignedRecord
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

private const val UNSIGNED: String = "unsigned"

internal class PluginDraftService(private val source: PluginSource, draft: DraftService) :
    PluginSource by source,
    Service {
    private val drafted: DraftedRecords<List<PluginRecord>> = DraftedRecords(stored = source.records, draft = draft)

    private val allowance: DraftedRecords<UnsignedRecord> = DraftedRecords(stored = source.unsigned, draft = draft)

    private val refusals: MutableStateFlow<Map<String, PluginFault>> = MutableStateFlow(emptyMap())

    override val records: LiveValue<List<PluginRecord>> =
        liveValueOf(changes = combine(drafted.records.changes, refusals, ::explained)) {
            explained(plugins = drafted.records.current(), refusals = refusals.value)
        }

    override val unsigned: LiveValue<UnsignedRecord> = allowance.records

    override suspend fun enable(id: String, isEnabled: Boolean): PluginFault? {
        val save = suspend { isSwitched(id = id, isEnabled = isEnabled) }
        refusals.update { kept -> kept - id }
        val _ = drafted.write(name = id, save = save) { plugins ->
            plugins.map { plugin -> plugin.copy(isEnabled = isEnabled).takeIf { plugin.id == id } ?: plugin }
        }
        return null
    }

    override suspend fun allowUnsigned(isAllowed: Boolean): PluginFault? {
        val save = suspend { source.allowUnsigned(isAllowed) == null }
        val _ = allowance.write(name = UNSIGNED, save = save) { record -> record.copy(isChosen = isAllowed) }
        return null
    }

    override suspend fun uninstall(id: String, isErasing: Boolean): PluginFault? {
        drafted.withdraw(id)
        return source.uninstall(id = id, isErasing = isErasing)
    }

    private suspend fun isSwitched(id: String, isEnabled: Boolean): Boolean {
        val fault = source.enable(id = id, isEnabled = isEnabled) ?: return true
        refusals.update { kept -> kept + (id to fault) }
        return false
    }

    private fun explained(plugins: List<PluginRecord>, refusals: Map<String, PluginFault>): List<PluginRecord> {
        val stored = source.records.current()
        val switched = plugins.filterNot { plugin ->
            stored.any { found -> found.id == plugin.id && found.isEnabled == plugin.isEnabled }
        }
        return plugins.map { plugin -> plugin.copy(refused = refusals[plugin.id].takeIf { plugin in switched }) }
    }
}
