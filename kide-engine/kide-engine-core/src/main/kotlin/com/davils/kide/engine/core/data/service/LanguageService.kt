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

package com.davils.kide.engine.core.data.service

import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.source.LanguageSource
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.kiro.translation.core.tag.LanguageTag
import kotlinx.coroutines.flow.combine

internal class LanguageService(private val translator: Translator) : LanguageSource, Service {
    override val records: LiveValue<LanguageRecord> =
        liveValueOf(changes = combine(translator.choice, translator.enforcement, ::recordOf)) {
            recordOf(choice = translator.choice.value, isEnforced = translator.enforcement.value)
        }

    override suspend fun write(tag: String?): Boolean {
        val choice = translator.choice.value
        return translator.choose(LanguageChoice(language = tag?.let(LanguageTag::of), region = choice.region))
    }

    private fun recordOf(choice: LanguageChoice, isEnforced: Boolean): LanguageRecord = LanguageRecord(
        chosen = choice.language?.let { tag -> "$tag" },
        languages = translator.choices,
        isEnforced = isEnforced,
    )
}
