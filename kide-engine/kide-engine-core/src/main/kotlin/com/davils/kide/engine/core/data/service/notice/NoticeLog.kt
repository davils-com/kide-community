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

package com.davils.kide.engine.core.data.service.notice

import com.davils.kide.engine.core.data.dto.notice.NoticeRecord
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log

internal class NoticeLog(private val logger: Logger) {
    fun shown(notice: NoticeRecord) {
        val level = LogLevel.Info.takeIf { notice.level == NoticeLevel.Info } ?: LogLevel.Warn
        logger.log(level) {
            field(name = "notice", value = notice.id)
            field(name = "plugin", value = notice.plugin)
            field(name = "level", value = notice.level.name)
            "The user was told something"
        }
    }
}
