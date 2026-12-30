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

package com.davils.kide.engine.core.data.source.plugin

import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.UnsignedRecord
import com.davils.kiro.application.core.data.DataSource
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString

internal interface PluginSource : DataSource {
    val records: LiveValue<List<PluginRecord>>
    val unsigned: LiveValue<UnsignedRecord>
    val isSafeMode: Boolean

    suspend fun inspect(archive: ByteString): Outcome<CandidateRecord, PluginFault>

    suspend fun install(archive: ByteString, isTrusting: Boolean): PluginFault?

    suspend fun enable(id: String, isEnabled: Boolean): PluginFault?

    suspend fun allowUnsigned(isAllowed: Boolean): PluginFault?

    suspend fun uninstall(id: String, isErasing: Boolean): PluginFault?

    fun crashed(id: String, failure: String)
}
