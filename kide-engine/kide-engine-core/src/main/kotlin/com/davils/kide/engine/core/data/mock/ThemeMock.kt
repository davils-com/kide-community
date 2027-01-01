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

package com.davils.kide.engine.core.data.mock

import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.data.source.ThemeSource
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.ui.core.scheme.ColorScheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class ThemeMock(
    records: List<ThemeRecord> = emptyList(),
    private val isWritable: Boolean = true,
    private val texts: Map<String, ThemeText> = emptyMap(),
) : ThemeSource,
    Mock {
    private val kept: MutableStateFlow<List<ThemeRecord>> = MutableStateFlow(BUILT_IN + records)

    override val records: LiveValue<List<ThemeRecord>> = kept.asLiveValue()

    override fun freeId(name: String): String {
        val base = name.lowercase().replace(oldChar = ' ', newChar = '-')
        val numbered = generateSequence(2) { number -> number + 1 }.map { number -> "$base-$number" }
        val taken = kept.value.map(ThemeRecord::id)
        return (sequenceOf(base) + numbered).first { id -> id !in taken }
    }

    override suspend fun write(id: String, scheme: ColorScheme): Boolean = change { themes ->
        themes.filter { theme -> theme.id != id } + ThemeRecord(id = id, scheme = scheme)
    }

    override suspend fun remove(id: String): Boolean = change { themes -> themes.filter { theme -> theme.id != id } }

    override suspend fun textOf(scheme: ColorScheme): String? = "name: ${scheme.name}".takeIf { isWritable }

    override suspend fun read(text: String, name: String): ThemeText = texts[text] ?: ThemeText.Invalid

    private fun change(change: (List<ThemeRecord>) -> List<ThemeRecord>): Boolean {
        if (isWritable) kept.update(change)
        return isWritable
    }

    private companion object {
        val BUILT_IN: List<ThemeRecord> = listOf(
            ThemeRecord("kiro-light", ColorScheme(name = "Light", isDark = false), ThemeOrigin.Kiro),
            ThemeRecord("kiro-dark", ColorScheme(name = "Dark", isDark = true), ThemeOrigin.Kiro),
        )
    }
}
