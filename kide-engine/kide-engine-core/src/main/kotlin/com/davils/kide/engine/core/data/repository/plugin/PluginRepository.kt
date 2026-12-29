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
import com.davils.kide.engine.core.data.mapper.candidateOf
import com.davils.kide.engine.core.data.mapper.pluginOf
import com.davils.kide.engine.core.data.mapper.refusalOf
import com.davils.kide.engine.core.data.source.PluginSource
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.PluginCandidate
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize
import com.davils.kore.core.size.bytes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.io.bytestring.ByteString

internal class PluginRepository(private val source: PluginSource) {
    val plugins: Flow<List<InstalledPlugin>> = source.records.map { records -> records.map(::pluginOf) }

    val largest: DataSize = ArchiveLimits.DEFAULT.archiveBytes.bytes

    val isSafeMode: Boolean get() = source.isSafeMode

    val isUnsignedAllowed: Boolean get() = source.isUnsignedAllowed

    fun current(): List<InstalledPlugin> = source.records.value.map(::pluginOf)

    fun icons(): Map<String, PluginIcon?> = current().associate { plugin -> plugin.id to plugin.icon }

    suspend fun inspect(archive: ByteString): Outcome<PluginCandidate, Refusal> =
        when (val inspected = source.inspect(archive)) {
            is Outcome.Success -> Outcome.Success(candidateOf(inspected.value))
            is Outcome.Failure -> Outcome.Failure(refusalOf(inspected.failure))
        }

    suspend fun install(archive: ByteString, isTrusting: Boolean): Refusal? {
        val fault = source.install(archive = archive, isTrusting = isTrusting)
        return fault?.let(::refusalOf)
    }

    suspend fun enable(id: String, isEnabled: Boolean): Refusal? {
        val fault = source.enable(id = id, isEnabled = isEnabled)
        return fault?.let(::refusalOf)
    }

    suspend fun uninstall(id: String, isErasing: Boolean): Refusal? {
        val fault = source.uninstall(id = id, isErasing = isErasing)
        return fault?.let(::refusalOf)
    }
}
