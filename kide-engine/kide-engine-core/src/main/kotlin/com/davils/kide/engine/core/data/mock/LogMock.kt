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

import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.source.LogSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kore.core.size.DataSize
import com.davils.kore.kheck.LogLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration

internal class LogMock(record: LogRecord, private val isWritable: Boolean = true) : LogSource, Mock {
    private val kept: MutableStateFlow<LogRecord> = MutableStateFlow(record)

    override val records: LiveValue<LogRecord> = kept.asLiveValue()

    override suspend fun writeLevel(level: LogLevel): Boolean = write { record -> record.copy(level = level) }

    override suspend fun writeMaxAge(age: Duration): Boolean = writeFile { file -> file.copy(maxAge = age) }

    override suspend fun writeMaxTotalSize(size: DataSize): Boolean =
        writeFile { file -> file.copy(maxTotalSize = size) }

    private fun writeFile(change: (LogFileRecord) -> LogFileRecord): Boolean =
        write { record -> record.copy(file = record.file?.let(change)) }

    private fun write(change: (LogRecord) -> LogRecord): Boolean {
        if (isWritable) kept.update(change)
        return isWritable
    }
}
