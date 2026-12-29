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
import com.davils.kide.engine.core.domain.model.appearance.Display
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import kotlin.math.roundToInt

private const val PERCENT: Float = 100f

internal fun displayOf(record: AppearanceRecord): Display = Display(
    fontSize = Setting(value = fontSizeOf(record.textScale), isEnforced = record.isTextScaleEnforced),
    interfaceScale = Setting(
        value = interfaceScaleOf(record.interfaceScale),
        isEnforced = record.isInterfaceScaleEnforced,
    ),
)

internal fun textScaleOf(size: FontSize): Float = size.points.toFloat() / FontSize.Default.points

internal fun fontSizeOf(textScale: Float): FontSize = FontSize((textScale * FontSize.Default.points).roundToInt())

internal fun factorOf(scale: InterfaceScale): Float = scale.percent / PERCENT

internal fun interfaceScaleOf(factor: Float): InterfaceScale = InterfaceScale((factor * PERCENT).roundToInt())
