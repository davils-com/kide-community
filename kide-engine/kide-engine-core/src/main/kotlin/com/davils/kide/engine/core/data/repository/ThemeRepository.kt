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

package com.davils.kide.engine.core.data.repository

import com.davils.kide.engine.core.data.mapper.ThemeMapper
import com.davils.kide.engine.core.data.source.ThemeSource
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kore.core.outcome.Outcome

internal class ThemeRepository(source: ThemeSource, private val mapper: ThemeMapper = ThemeMapper()) :
    Repository<ThemeSource>(source) {
    val themes: LiveValue<List<Theme>> = source.records.map(mapper::toDomainList)

    suspend fun create(scheme: ColorScheme): String? {
        val id = source.freeId(scheme.name)
        return id.takeIf { source.write(id = id, scheme = scheme) }
    }

    suspend fun change(id: String, scheme: ColorScheme): Boolean = source.write(id = id, scheme = scheme)

    suspend fun remove(id: String): Boolean = source.remove(id)

    suspend fun textOf(scheme: ColorScheme): String? = source.textOf(scheme)

    suspend fun read(text: String, name: String): Outcome<ColorScheme, ThemeProblem> =
        mapper.readOf(source.read(text = text, name = name))
}
