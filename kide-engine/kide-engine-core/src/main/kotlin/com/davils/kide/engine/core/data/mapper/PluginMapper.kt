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

package com.davils.kide.engine.core.data.mapper

import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.PublisherRecord
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.PluginCandidate
import com.davils.kide.engine.core.domain.model.plugin.PluginStatus
import com.davils.kide.engine.core.domain.model.plugin.Publisher
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason

private const val GROUP: Int = 4

internal fun pluginOf(record: PluginRecord): InstalledPlugin = InstalledPlugin(
    id = record.id,
    name = record.name,
    version = record.version,
    status = statusOf(record),
    publisher = record.publisher?.let(::publisherOf),
    icon = record.icon,
    isEnabled = record.isEnabled,
    isRestartNeeded = record.isRetained,
    refusal = record.fault?.let(::refusalOf),
)

internal fun candidateOf(record: CandidateRecord): PluginCandidate = PluginCandidate(
    id = record.id,
    name = record.name,
    version = record.version,
    description = record.description,
    publisher = record.publisher?.let(::publisherOf),
    capabilities = record.capabilities.sorted(),
    icon = record.icon,
    installedVersion = record.installedVersion,
    isTrusted = record.isTrusted,
    isOtherPublisher = record.isOtherPublisher,
)

internal fun refusalOf(fault: PluginFault): Refusal =
    Refusal(reason = RefusalReason.valueOf(fault.kind.name), plugins = fault.plugins)

private fun statusOf(record: PluginRecord): PluginStatus {
    val states = listOf(
        PluginStatus.Failed to (record.fault != null),
        PluginStatus.Running to record.isRunning,
        PluginStatus.Waiting to record.isEnabled,
    )
    val found = states.firstOrNull { (_, isShown) -> isShown }
    return found?.first ?: PluginStatus.Disabled
}

private fun publisherOf(record: PublisherRecord): Publisher {
    val groups = record.fingerprint.uppercase().chunked(GROUP)
    return Publisher(name = record.name, fingerprint = groups.joinToString(" "))
}
