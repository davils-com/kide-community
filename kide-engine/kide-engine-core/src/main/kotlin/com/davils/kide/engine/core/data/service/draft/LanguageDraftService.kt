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

import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.source.LanguageSource
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue

private const val LANGUAGE: String = "language"

internal class LanguageDraftService(private val source: LanguageSource, draft: DraftService) :
    LanguageSource,
    Service {
    private val drafted: DraftedRecords<LanguageRecord> = DraftedRecords(stored = source.records, draft = draft)

    override val records: LiveValue<LanguageRecord> = drafted.records

    override suspend fun write(tag: String?): Boolean =
        drafted.write(name = LANGUAGE, save = { source.write(tag) }) { record -> record.copy(chosen = tag) }
}
