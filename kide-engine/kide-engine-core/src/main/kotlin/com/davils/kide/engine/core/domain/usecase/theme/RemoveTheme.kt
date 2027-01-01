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
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kiro.application.core.domain.UseCase

internal class RemoveTheme(private val themes: ThemeRepository, private val appearance: AppearanceRepository) :
    UseCase<Theme, Boolean> {
    override suspend fun invoke(input: Theme): Boolean {
        val isRemoved = input.isOwn && themes.remove(input.id)
        return isRemoved && isLeft(input)
    }

    private suspend fun isLeft(theme: Theme): Boolean {
        val display = appearance.display.current()
        val choices = mapOf(false to display.lightTheme, true to display.darkTheme)
        val left = choices.filterValues { choice -> choice.value == theme.id && !choice.isEnforced }
        return left.keys.all { isDark -> appearance.chooseTheme(isDark = isDark, id = null) }
    }
}
