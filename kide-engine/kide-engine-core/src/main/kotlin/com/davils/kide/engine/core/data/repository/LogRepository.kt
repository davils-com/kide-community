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

package com.davils.kide.engine.core.data.repository

import com.davils.kide.engine.core.data.mapper.LogMapper
import com.davils.kide.engine.core.data.source.LogSource
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kide.engine.core.domain.model.log.Protocol
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.kore.core.size.mebibytes
import kotlin.time.Duration.Companion.days

internal class LogRepository(source: LogSource, private val mapper: LogMapper = LogMapper()) :
    Repository<LogSource>(source) {
    val protocol: LiveValue<Protocol> = source.records.map(mapper::toDomain)

    suspend fun choose(verbosity: LogVerbosity): Boolean = source.writeLevel(mapper.levelOf(verbosity))

    suspend fun keepFor(days: Int): Boolean = source.writeMaxAge(days.days)

    suspend fun keepAtMost(mebibytes: Int): Boolean = source.writeMaxTotalSize(mebibytes.mebibytes)
}
