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

import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.data.source.ThemeSource
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.ui.core.scheme.ColorScheme

internal class ThemeDraftService(private val source: ThemeSource, draft: DraftService) : ThemeSource, Service {
    private val drafted: DraftedRecords<List<ThemeRecord>> =
        DraftedRecords(stored = source.records, draft = draft, isFirst = true)

    override val records: LiveValue<List<ThemeRecord>> = drafted.records

    override fun freeId(name: String): String {
        val taken = drafted.records.current().map(ThemeRecord::id)
        val names = generateSequence(2) { number -> number + 1 }.map { number -> "$name $number" }
        val ids = (sequenceOf(name) + names).map(source::freeId)
        return ids.first { id -> id !in taken }
    }

    override suspend fun write(id: String, scheme: ColorScheme): Boolean {
        val record = ThemeRecord(id = id, scheme = scheme)
        return drafted.write(name = id, save = { source.write(id = id, scheme = scheme) }) { themes ->
            val added = record.takeIf { themes.none { theme -> theme.id == id } }
            themes.map { theme -> record.takeIf { theme.id == id } ?: theme } + listOfNotNull(added)
        }
    }

    override suspend fun remove(id: String): Boolean =
        drafted.write(name = id, save = { source.remove(id) }) { themes ->
            themes.filter { theme -> theme.id != id }
        }

    override suspend fun textOf(scheme: ColorScheme): String? = source.textOf(scheme)

    override suspend fun read(text: String, name: String): ThemeText = source.read(text = text, name = name)
}
