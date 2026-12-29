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

import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.source.LogSource
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kore.core.size.DataSize
import com.davils.kore.kheck.LogLevel
import kotlin.time.Duration

private const val LEVEL: String = "level"

private const val MAX_AGE: String = "maxAge"

private const val MAX_TOTAL_SIZE: String = "maxTotalSize"

internal class LogDraftService(private val source: LogSource, draft: DraftService) :
    LogSource,
    Service {
    private val drafted: DraftedRecords<LogRecord> = DraftedRecords(stored = source.records, draft = draft)

    override val records: LiveValue<LogRecord> = drafted.records

    override suspend fun writeLevel(level: LogLevel): Boolean =
        drafted.write(name = LEVEL, save = { source.writeLevel(level) }) { record -> record.copy(level = level) }

    override suspend fun writeMaxAge(age: Duration): Boolean =
        drafted.write(name = MAX_AGE, save = { source.writeMaxAge(age) }) { record ->
            record.copy(file = record.file?.copy(maxAge = age))
        }

    override suspend fun writeMaxTotalSize(size: DataSize): Boolean =
        drafted.write(name = MAX_TOTAL_SIZE, save = { source.writeMaxTotalSize(size) }) { record ->
            record.copy(file = record.file?.copy(maxTotalSize = size))
        }
}
