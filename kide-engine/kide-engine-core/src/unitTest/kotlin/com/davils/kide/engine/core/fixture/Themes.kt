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

package com.davils.kide.engine.core.fixture

import androidx.compose.ui.graphics.Color
import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme

internal val Night: ColorScheme =
    ColorScheme(name = "Night", isDark = true, base = mapOf(BaseColor.Accent to Color.Cyan))

internal val NightRecord: ThemeRecord = ThemeRecord(id = "night", scheme = Night)

internal val StudioRecord: ThemeRecord =
    ThemeRecord(id = "studio", scheme = ColorScheme(name = "Studio", isDark = false), origin = ThemeOrigin.Policy)
