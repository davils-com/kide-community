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

import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kore.core.outcome.Outcome

internal class ImportTheme(private val themes: ThemeRepository) :
    UseCase<ImportThemeInput, Outcome<String, ThemeProblem>> {
    override suspend fun invoke(input: ImportThemeInput): Outcome<String, ThemeProblem> =
        when (val read = themes.read(text = input.text, name = input.name)) {
            is Outcome.Success -> kept(themes.create(read.value))
            is Outcome.Failure -> read
        }

    private fun kept(id: String?): Outcome<String, ThemeProblem> {
        val created = id ?: return Outcome.Failure(ThemeProblem.NotSaved)
        return Outcome.Success(created)
    }
}
