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

import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.log.LogKeeping
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kide.engine.core.domain.model.log.Protocol
import com.davils.kiro.application.core.data.ToDomainMapper
import com.davils.kore.core.size.DataSize
import com.davils.kore.kheck.LogLevel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

private const val MOST_DAYS: Long = Int.MAX_VALUE - 1L

internal class LogMapper : ToDomainMapper<LogRecord, Protocol> {
    override fun toDomain(dto: LogRecord): Protocol = Protocol(
        verbosity = Setting(value = verbosityOf(dto.level), isEnforced = dto.isLevelEnforced),
        keeping = dto.file?.let(::keepingOf),
        isReadable = !dto.isDegraded,
    )

    fun levelOf(verbosity: LogVerbosity): LogLevel = when (verbosity) {
        LogVerbosity.Off -> LogLevel.Off
        LogVerbosity.Error -> LogLevel.Error
        LogVerbosity.Warning -> LogLevel.Warn
        LogVerbosity.Info -> LogLevel.Info
        LogVerbosity.Debug -> LogLevel.Debug
        LogVerbosity.Trace -> LogLevel.Trace
    }

    private fun verbosityOf(level: LogLevel): LogVerbosity = when (level) {
        LogLevel.Off -> LogVerbosity.Off
        LogLevel.Error -> LogVerbosity.Error
        LogLevel.Warn -> LogVerbosity.Warning
        LogLevel.Info -> LogVerbosity.Info
        LogLevel.Debug -> LogVerbosity.Debug
        LogLevel.Trace -> LogVerbosity.Trace
    }

    private fun keepingOf(record: LogFileRecord): LogKeeping = LogKeeping(
        days = Setting(value = record.maxAge?.let(::daysOf), isEnforced = record.isMaxAgeEnforced),
        mebibytes = Setting(
            value = record.maxTotalSize?.let(::mebibytesOf),
            isEnforced = record.isMaxTotalSizeEnforced,
        ),
        location = record.location,
    )

    private fun daysOf(age: Duration): Int {
        val days = age.inWholeDays.coerceAtMost(MOST_DAYS).toInt()
        if (days.days < age) return days + 1
        return days
    }

    private fun mebibytesOf(size: DataSize): Int {
        val mebibytes = size.bytes.ceilDiv(DataSize.MEBIBYTE)
        return mebibytes.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }
}

private fun Long.ceilDiv(divisor: Long): Long = this / divisor + (this % divisor).coerceAtMost(maximumValue = 1L)
