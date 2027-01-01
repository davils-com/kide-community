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

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.Display
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.core.data.ToDomainMapper
import kotlin.math.roundToInt

private const val PERCENT: Float = 100f

internal class AppearanceMapper : ToDomainMapper<AppearanceRecord, Display> {
    override fun toDomain(dto: AppearanceRecord): Display = Display(
        scheme = Setting(value = schemeOf(dto.mode), isEnforced = dto.isModeEnforced),
        fontSize = Setting(value = fontSizeOf(dto.textScale), isEnforced = dto.isTextScaleEnforced),
        interfaceScale = Setting(
            value = interfaceScaleOf(dto.interfaceScale),
            isEnforced = dto.isInterfaceScaleEnforced,
        ),
        lightTheme = Setting(value = dto.lightTheme, isEnforced = dto.isLightThemeEnforced),
        darkTheme = Setting(value = dto.darkTheme, isEnforced = dto.isDarkThemeEnforced),
        areOwnThemesAllowed = dto.areOwnThemesAllowed,
    )

    fun modeOf(scheme: ColorScheme): ColorMode = when (scheme) {
        ColorScheme.System -> ColorMode.System
        ColorScheme.Light -> ColorMode.Light
        ColorScheme.Dark -> ColorMode.Dark
    }

    fun textScaleOf(size: FontSize): Float = size.points.toFloat() / FontSize.Default.points

    fun factorOf(scale: InterfaceScale): Float = scale.percent / PERCENT

    private fun schemeOf(mode: ColorMode): ColorScheme = when (mode) {
        ColorMode.System -> ColorScheme.System
        ColorMode.Light -> ColorScheme.Light
        ColorMode.Dark -> ColorScheme.Dark
    }

    private fun fontSizeOf(textScale: Float): FontSize = FontSize((textScale * FontSize.Default.points).roundToInt())

    private fun interfaceScaleOf(factor: Float): InterfaceScale = InterfaceScale((factor * PERCENT).roundToInt())
}
