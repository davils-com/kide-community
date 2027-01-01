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

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.source.AppearanceSource
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.combine

internal class AppearanceService(private val state: AppearanceState) : AppearanceSource, Service {
    override val records: LiveValue<AppearanceRecord> =
        liveValueOf(changes = combine(state.value, state.enforcement, ::recordOf)) {
            recordOf(appearance = state.value.value, enforcement = state.enforcement.value)
        }

    override suspend fun writeMode(mode: ColorMode): Boolean =
        state.change { appearance -> appearance.copy(mode = mode) }

    override suspend fun writeTextScale(scale: Float): Boolean =
        state.change { appearance -> appearance.copy(textScale = scale) }

    override suspend fun writeInterfaceScale(scale: Float): Boolean =
        state.change { appearance -> appearance.copy(interfaceScale = scale) }

    override suspend fun writeTheme(isDark: Boolean, id: String?): Boolean = state.change { appearance ->
        when (isDark) {
            true -> appearance.copy(darkTheme = id)
            false -> appearance.copy(lightTheme = id)
        }
    }
}

private fun recordOf(appearance: Appearance, enforcement: AppearanceEnforcement): AppearanceRecord = AppearanceRecord(
    textScale = appearance.textScale,
    interfaceScale = appearance.interfaceScale,
    mode = appearance.mode,
    isTextScaleEnforced = enforcement.isTextScaleEnforced,
    isInterfaceScaleEnforced = enforcement.isInterfaceScaleEnforced,
    isModeEnforced = enforcement.isModeEnforced,
    lightTheme = appearance.lightTheme,
    darkTheme = appearance.darkTheme,
    isLightThemeEnforced = enforcement.isLightThemeEnforced,
    isDarkThemeEnforced = enforcement.isDarkThemeEnforced,
    areOwnThemesAllowed = appearance.areOwnThemesAllowed,
)
