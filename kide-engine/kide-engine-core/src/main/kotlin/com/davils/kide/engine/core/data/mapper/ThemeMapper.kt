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

import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeOwner
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.core.data.ToDomainMapper
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kore.core.outcome.Outcome

internal class ThemeMapper : ToDomainMapper<ThemeRecord, Theme> {
    override fun toDomain(dto: ThemeRecord): Theme =
        Theme(id = dto.id, scheme = dto.scheme, owner = ownerOf(dto.origin))

    fun readOf(text: ThemeText): Outcome<ColorScheme, ThemeProblem> = when (text) {
        is ThemeText.Read -> Outcome.Success(text.scheme)
        ThemeText.Newer -> Outcome.Failure(ThemeProblem.Newer)
        ThemeText.Invalid -> Outcome.Failure(ThemeProblem.Invalid)
    }

    private fun ownerOf(origin: ThemeOrigin): ThemeOwner = when (origin) {
        ThemeOrigin.Kiro -> ThemeOwner.Kide
        ThemeOrigin.Application -> ThemeOwner.Plugin
        ThemeOrigin.System -> ThemeOwner.Computer
        ThemeOrigin.User -> ThemeOwner.User
        ThemeOrigin.Policy -> ThemeOwner.Administrator
    }
}
