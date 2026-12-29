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

import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.language.LanguageOption
import com.davils.kide.engine.core.domain.model.language.Speech
import com.davils.kiro.application.core.data.ToDomainMapper

internal class LanguageMapper : ToDomainMapper<LanguageRecord, Speech> {
    override fun toDomain(dto: LanguageRecord): Speech = Speech(
        language = Setting(value = dto.chosen, isEnforced = dto.isEnforced),
        options = dto.languages.map { language ->
            LanguageOption(tag = "${language.tag}", name = language.nativeName, isDraft = language.isDraft)
        },
    )
}
