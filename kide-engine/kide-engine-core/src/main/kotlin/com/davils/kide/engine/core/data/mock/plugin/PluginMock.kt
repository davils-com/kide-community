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

import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.UnsignedRecord
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.io.bytestring.ByteString

internal class PluginMock(
    plugins: List<PluginRecord> = emptyList(),
    private val candidate: Outcome<CandidateRecord, PluginFault> = Outcome.Failure(PluginFault(FaultKind.NoPlugin)),
    private val fault: PluginFault? = null,
    override val isSafeMode: Boolean = false,
    allowance: UnsignedRecord = UnsignedRecord(),
) : PluginSource,
    Mock {
    private val kept: MutableStateFlow<List<PluginRecord>> = MutableStateFlow(plugins)

    private val allowed: MutableStateFlow<UnsignedRecord> = MutableStateFlow(allowance)

    override val unsigned: LiveValue<UnsignedRecord> = allowed.asLiveValue()

    override val records: LiveValue<List<PluginRecord>> = kept.asLiveValue()

    override suspend fun inspect(archive: ByteString): Outcome<CandidateRecord, PluginFault> = candidate

    override suspend fun install(archive: ByteString, isTrusting: Boolean): PluginFault? = change { plugins ->
        val added = candidate.getOrNull()?.let { found ->
            PluginRecord(id = found.id, name = found.name, version = found.version, isRunning = true)
        }
        plugins + listOfNotNull(added)
    }

    override suspend fun enable(id: String, isEnabled: Boolean): PluginFault? = change { plugins ->
        plugins.map { plugin ->
            val changed = plugin.copy(isEnabled = isEnabled, isRunning = isEnabled)
            changed.takeIf { plugin.id == id } ?: plugin
        }
    }

    override suspend fun allowUnsigned(isAllowed: Boolean): PluginFault? {
        if (fault == null) allowed.update { record -> record.copy(isChosen = isAllowed) }
        return fault
    }

    override suspend fun uninstall(id: String, isErasing: Boolean): PluginFault? =
        change { plugins -> plugins.filterNot { plugin -> plugin.id == id } }

    override fun crashed(id: String, failure: String) {
        kept.update { plugins ->
            plugins.map { plugin ->
                val crashed = plugin.copy(fault = PluginFault(FaultKind.Crashed))
                crashed.takeIf { plugin.id == id } ?: plugin
            }
        }
    }

    private fun change(transform: (List<PluginRecord>) -> List<PluginRecord>): PluginFault? {
        if (fault == null) kept.update(transform)
        return fault
    }
}
