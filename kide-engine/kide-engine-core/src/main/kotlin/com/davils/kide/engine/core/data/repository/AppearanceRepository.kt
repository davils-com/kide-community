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

import com.davils.kide.engine.core.data.mapper.AppearanceMapper
import com.davils.kide.engine.core.data.source.AppearanceSource
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.Display
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.map

internal class AppearanceRepository(
    source: AppearanceSource,
    private val mapper: AppearanceMapper = AppearanceMapper(),
) : Repository<AppearanceSource>(source) {
    val display: LiveValue<Display> = source.records.map(mapper::toDomain)

    suspend fun choose(scheme: ColorScheme): Boolean = source.writeMode(mapper.modeOf(scheme))

    suspend fun choose(size: FontSize): Boolean = source.writeTextScale(mapper.textScaleOf(size))

    suspend fun choose(scale: InterfaceScale): Boolean = source.writeInterfaceScale(mapper.factorOf(scale))

    suspend fun chooseTheme(isDark: Boolean, id: String?): Boolean = source.writeTheme(isDark = isDark, id = id)
}
