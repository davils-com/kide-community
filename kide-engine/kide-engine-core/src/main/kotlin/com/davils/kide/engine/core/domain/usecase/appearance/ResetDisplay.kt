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

package com.davils.kide.engine.core.domain.usecase.appearance

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kiro.application.core.domain.UseCase

internal class ResetDisplay(private val repository: AppearanceRepository) : UseCase<Unit, Boolean> {
    override suspend fun invoke(input: Unit): Boolean {
        (val scheme, val fontSize, val interfaceScale) = repository.display.current()
        val isSchemeReset = scheme.isEnforced || repository.choose(ColorScheme.System)
        val isSizeReset = fontSize.isEnforced || repository.choose(FontSize.Default)
        val isScaleReset = interfaceScale.isEnforced || repository.choose(InterfaceScale.Default)
        return isSchemeReset && isSizeReset && isScaleReset
    }
}
