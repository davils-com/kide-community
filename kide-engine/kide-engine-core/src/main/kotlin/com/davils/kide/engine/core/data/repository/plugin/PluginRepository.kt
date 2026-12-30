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

import com.davils.kaddon.archive.ArchiveLimits
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.UnsignedRecord
import com.davils.kide.engine.core.data.mapper.plugin.CandidateMapper
import com.davils.kide.engine.core.data.mapper.plugin.PluginMapper
import com.davils.kide.engine.core.data.mapper.plugin.RefusalMapper
import com.davils.kide.engine.core.data.mapper.plugin.UnsignedMapper
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.domain.model.plugin.PluginCandidate
import com.davils.kide.engine.core.domain.model.plugin.PluginOverview
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize
import com.davils.kore.core.size.bytes
import kotlinx.coroutines.flow.combine
import kotlinx.io.bytestring.ByteString

private val LARGEST: DataSize = ArchiveLimits.DEFAULT.archiveBytes.bytes

internal class PluginRepository(
    source: PluginSource,
    private val plugin: PluginMapper = PluginMapper(),
    private val candidate: CandidateMapper = CandidateMapper(),
    private val refusal: RefusalMapper = RefusalMapper(),
    private val unsigned: UnsignedMapper = UnsignedMapper(),
) : Repository<PluginSource>(source) {
    val overview: LiveValue<PluginOverview> =
        liveValueOf(changes = combine(source.records.changes, source.unsigned.changes, ::overviewOf)) {
            overviewOf(records = source.records.current(), allowance = source.unsigned.current())
        }

    fun icons(): Map<String, PluginIcon?> = overview.current().plugins.associate { plugin -> plugin.id to plugin.icon }

    suspend fun inspect(archive: ByteString): Outcome<PluginCandidate, Refusal> =
        when (val inspected = source.inspect(archive)) {
            is Outcome.Success -> Outcome.Success(candidate.toDomain(inspected.value))
            is Outcome.Failure -> Outcome.Failure(refusal.toDomain(inspected.failure))
        }

    suspend fun install(archive: ByteString, isTrusting: Boolean): Refusal? {
        val fault = source.install(archive = archive, isTrusting = isTrusting)
        return fault?.let(refusal::toDomain)
    }

    suspend fun enable(id: String, isEnabled: Boolean): Refusal? {
        val fault = source.enable(id = id, isEnabled = isEnabled)
        return fault?.let(refusal::toDomain)
    }

    suspend fun allowUnsigned(isAllowed: Boolean): Refusal? {
        val fault = source.allowUnsigned(isAllowed)
        return fault?.let(refusal::toDomain)
    }

    suspend fun uninstall(id: String, isErasing: Boolean): Refusal? {
        val fault = source.uninstall(id = id, isErasing = isErasing)
        return fault?.let(refusal::toDomain)
    }

    private fun overviewOf(records: List<PluginRecord>, allowance: UnsignedRecord): PluginOverview = PluginOverview(
        plugins = plugin.toDomainList(records),
        largest = LARGEST,
        isSafeMode = source.isSafeMode,
        unsigned = unsigned.toDomain(allowance),
    )
}
