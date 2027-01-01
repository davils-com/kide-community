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

package com.davils.kide.engine.core.domain.usecase.theme

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.domain.model.appearance.Display
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeOverview
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.WatchUseCase
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.combine

internal class WatchThemes(private val themes: ThemeRepository, private val appearance: AppearanceRepository) :
    WatchUseCase<Unit, ThemeOverview> {
    override fun invoke(input: Unit): LiveValue<ThemeOverview> = liveValueOf(
        changes = combine(themes.themes.changes, appearance.display.changes, ::overviewOf),
    ) { overviewOf(themes = themes.themes.current(), display = appearance.display.current()) }

    private fun overviewOf(themes: List<Theme>, display: Display): ThemeOverview = ThemeOverview(
        themes = themes,
        light = display.lightTheme,
        dark = display.darkTheme,
        areOwnAllowed = display.areOwnThemesAllowed,
    )
}
