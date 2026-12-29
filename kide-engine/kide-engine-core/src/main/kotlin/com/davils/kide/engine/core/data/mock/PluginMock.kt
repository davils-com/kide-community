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

package com.davils.kide.engine.core.data.mock

import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.source.PluginSource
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
    override val isUnsignedAllowed: Boolean = false,
) : PluginSource {
    override val records: MutableStateFlow<List<PluginRecord>> = MutableStateFlow(plugins)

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

    override suspend fun uninstall(id: String, isErasing: Boolean): PluginFault? =
        change { plugins -> plugins.filterNot { plugin -> plugin.id == id } }

    private fun change(transform: (List<PluginRecord>) -> List<PluginRecord>): PluginFault? {
        if (fault == null) records.update(transform)
        return fault
    }
}
