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

package com.davils.kide.plugin.mail.data.mapper

import com.davils.kide.plugin.mail.data.dto.account.MailSettings
import com.davils.kide.plugin.mail.data.dto.account.ReadingRecord
import com.davils.kide.plugin.mail.domain.model.account.Preferences
import com.davils.kide.plugin.mail.domain.model.account.ReadMoment
import com.davils.kiro.application.core.data.ToDomainMapper

internal class PreferenceMapper : ToDomainMapper<MailSettings, Preferences> {
    override fun toDomain(dto: MailSettings): Preferences = Preferences(
        isUnified = dto.isUnified,
        isThreaded = dto.isThreaded,
        reading = momentOf(dto.reading),
        isAdvancing = dto.isAdvancing,
        isQuoting = dto.isQuoting,
        isSigning = dto.isSigning,
        isKeeping = dto.isKeeping,
    )

    private fun momentOf(record: ReadingRecord): ReadMoment = when (record) {
        ReadingRecord.Opened -> ReadMoment.Opened
        ReadingRecord.Delayed -> ReadMoment.Delayed
        ReadingRecord.Never -> ReadMoment.Never
    }
}
