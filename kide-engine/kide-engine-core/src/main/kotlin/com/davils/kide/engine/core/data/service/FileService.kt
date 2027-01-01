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

package com.davils.kide.engine.core.data.service

import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kide.engine.core.data.service.state.StateFaults
import com.davils.kide.engine.core.data.source.FileSource
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.fault.ConfigFault
import com.davils.kiro.application.addon.config.fault.ConfigFaultReason
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.combine

internal class FileService(configs: Configs, states: StateFaults) : FileSource, Service {
    override val faults: LiveValue<List<FileFaultRecord>> =
        liveValueOf(changes = combine(configs.faults, states.all, ::recordsOf)) {
            recordsOf(configured = configs.faults.value, kept = states.all.value)
        }

    private fun recordsOf(configured: List<ConfigFault>, kept: Set<FileFaultRecord>): List<FileFaultRecord> =
        configured.map(::recordOf) + kept

    private fun recordOf(fault: ConfigFault): FileFaultRecord {
        val reason = when (fault.reason) {
            ConfigFaultReason.Newer -> FileFault.Newer
            ConfigFaultReason.Invalid -> FileFault.Invalid
        }
        return FileFaultRecord(file = "config://${fault.configuration}.yaml", fault = reason)
    }
}
