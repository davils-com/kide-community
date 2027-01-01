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

package com.davils.kide.engine.core.app.module.sample

import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kore.core.size.mebibytes
import com.davils.kore.kheck.LogLevel
import kotlin.time.Duration.Companion.days

internal object LogSamples {
    val record: LogRecord = LogRecord(
        level = LogLevel.Info,
        file = LogFileRecord(location = "/home/ada/.local/state/kide", maxAge = 14.days, maxTotalSize = 100.mebibytes),
    )
}
