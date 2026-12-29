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

package com.davils.kide.engine.core.app.addon.log

import com.davils.kheck.core.format.json.JsonLayout
import com.davils.kheck.konfig.settings.FileSinkSettings
import com.davils.kheck.konfig.settings.FormatSettings
import com.davils.kheck.konfig.settings.FormatType
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kheck.konfig.settings.MaskingSettings
import com.davils.kheck.konfig.settings.RetentionSettings
import com.davils.kheck.konfig.settings.RotationSettings
import com.davils.kide.engine.core.data.service.log.LOG_FILE
import com.davils.kore.core.size.gibibytes
import com.davils.kore.core.size.mebibytes
import com.davils.kore.kheck.LogLevel
import kotlin.time.Duration.Companion.days

private const val PERSONAL_DATA: String = "personal-data"

internal const val CONSOLE: String = "console"

internal const val LOG_PATH: String = "logs://kide.log"

internal val LOGGING_DEFAULTS: LoggingSettings = LoggingSettings(
    level = LogLevel.Info,
    masking = MaskingSettings(rules = listOf(PERSONAL_DATA)),
    sinks = mapOf(
        LOG_FILE to FileSinkSettings(
            path = LOG_PATH,
            rotation = RotationSettings(maxSize = 32.mebibytes),
            retention = RetentionSettings(maxFiles = null, maxAge = 30.days, maxTotalSize = 1.gibibytes),
            format = FormatSettings(type = FormatType.Json, layout = JsonLayout.Ecs),
            fallback = CONSOLE,
        ),
    ),
)
