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

package com.davils.kide.engine.core.data.service.log

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kheck.konfig.settings.FileSinkSettings
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.source.LogSource
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.konfig.store.Config
import com.davils.kore.core.size.DataSize
import com.davils.kore.kheck.LogLevel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val RETENTION: String = "retention"

private val CHECK_INTERVAL: Duration = 2.seconds

private val LEVEL: JsonPointer = JsonPointer.of("level")
private val MAX_AGE: JsonPointer = JsonPointer.of("sinks", LOG_FILE, RETENTION, "maxAge")
private val MAX_TOTAL_SIZE: JsonPointer = JsonPointer.of("sinks", LOG_FILE, RETENTION, "maxTotalSize")

private val checks: Flow<Unit> = flow {
    while (true) {
        emit(Unit)
        delay(CHECK_INTERVAL)
    }
}

internal class LogService(
    private val config: Config<LoggingSettings>,
    private val locate: (path: String) -> String,
) : LogSource,
    Service {
    private val checked: Flow<LogRecord> = combine(config.value, checks) { _, _ -> read() }

    override val records: LiveValue<LogRecord> =
        liveValueOf(changes = checked.distinctUntilChanged(), current = ::read)

    override suspend fun writeLevel(level: LogLevel): Boolean = write { settings -> settings.withLevel(level) }

    override suspend fun writeMaxAge(age: Duration): Boolean = write { settings -> settings.withMaxAge(age) }

    override suspend fun writeMaxTotalSize(size: DataSize): Boolean =
        write { settings -> settings.withMaxTotalSize(size) }

    private fun read(): LogRecord {
        val settings = config.value.value
        return LogRecord(
            level = settings.level ?: LogLevel.Info,
            file = settings.logFile?.let(::recordOf),
            isLevelEnforced = config.isEnforced(LEVEL),
            isDegraded = config.isDegraded,
        )
    }

    private suspend fun write(change: (LoggingSettings) -> LoggingSettings): Boolean {
        val result = config.update(transform = change)
        return result.isSaved
    }

    private fun recordOf(file: FileSinkSettings): LogFileRecord = LogFileRecord(
        location = locate(file.path),
        maxAge = file.retention.maxAge,
        maxTotalSize = file.retention.maxTotalSize,
        isMaxAgeEnforced = config.isEnforced(MAX_AGE),
        isMaxTotalSizeEnforced = config.isEnforced(MAX_TOTAL_SIZE),
    )
}
