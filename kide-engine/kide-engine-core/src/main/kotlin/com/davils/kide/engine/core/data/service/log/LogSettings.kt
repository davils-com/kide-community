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

import com.davils.kheck.konfig.settings.FileSinkSettings
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kheck.konfig.settings.RetentionSettings
import com.davils.kheck.konfig.settings.SinkSettings
import com.davils.kore.core.size.DataSize
import com.davils.kore.kheck.LogLevel
import kotlin.time.Duration

internal const val LOG_FILE: String = "file"

internal val LoggingSettings.logFile: FileSinkSettings? get() = sinks[LOG_FILE] as? FileSinkSettings

internal fun LoggingSettings.withLevel(level: LogLevel): LoggingSettings = replaced(level = level)

internal fun LoggingSettings.withMaxAge(age: Duration?): LoggingSettings = withRetention { retention ->
    RetentionSettings(maxFiles = retention.maxFiles, maxAge = age, maxTotalSize = retention.maxTotalSize)
}

internal fun LoggingSettings.withMaxTotalSize(size: DataSize?): LoggingSettings = withRetention { retention ->
    RetentionSettings(maxFiles = retention.maxFiles, maxAge = retention.maxAge, maxTotalSize = size)
}

private fun LoggingSettings.withRetention(change: (RetentionSettings) -> RetentionSettings): LoggingSettings {
    val file = logFile ?: return this
    return replaced(sinks = sinks + (LOG_FILE to file.keeping(change(file.retention))))
}

private fun LoggingSettings.replaced(
    level: LogLevel? = this.level,
    sinks: Map<String, SinkSettings> = this.sinks,
): LoggingSettings = LoggingSettings(
    level = level,
    loggers = loggers,
    masking = masking,
    sampling = sampling,
    intake = intake,
    enrichment = enrichment,
    sinks = sinks,
)

private fun FileSinkSettings.keeping(retention: RetentionSettings): FileSinkSettings = FileSinkSettings(
    path = path,
    rotation = rotation,
    retention = retention,
    compression = compression,
    durability = durability,
    lock = lock,
    lockTimeout = lockTimeout,
    maxWrite = maxWrite,
    level = level,
    format = format,
    overflow = overflow,
    capacity = capacity,
    maxBatch = maxBatch,
    markers = markers,
    isExclusive = isExclusive,
    fallback = fallback,
    integrity = integrity,
)
