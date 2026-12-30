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

package com.davils.kide.engine.core.data.mapper.plugin

import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.PluginStatus
import com.davils.kiro.application.core.data.ToDomainMapper

internal class PluginMapper(
    private val publisher: PublisherMapper = PublisherMapper(),
    private val refusal: RefusalMapper = RefusalMapper(),
) : ToDomainMapper<PluginRecord, InstalledPlugin> {
    override fun toDomain(dto: PluginRecord): InstalledPlugin =
        installedOf(dto = dto, refused = dto.fault ?: dto.refused)

    private fun installedOf(dto: PluginRecord, refused: PluginFault?): InstalledPlugin = InstalledPlugin(
        id = dto.id,
        name = dto.name,
        version = dto.version,
        status = statusOf(dto),
        publisher = dto.publisher?.let(publisher::toDomain),
        icon = dto.icon,
        isEnabled = dto.isEnabled,
        isRestartNeeded = dto.isRetained,
        refusal = refused?.let(refusal::toDomain),
    )

    private fun statusOf(record: PluginRecord): PluginStatus {
        val states = listOf(
            PluginStatus.Failed to (record.fault != null && record.fault.kind != FaultKind.Crashed),
            PluginStatus.Running to record.isRunning,
            PluginStatus.Waiting to record.isEnabled,
        )
        val found = states.firstOrNull { (_, isShown) -> isShown }
        return found?.first ?: PluginStatus.Disabled
    }
}
