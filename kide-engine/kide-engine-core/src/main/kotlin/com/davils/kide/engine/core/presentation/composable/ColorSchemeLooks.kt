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

package com.davils.kide.engine.core.presentation.composable

import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Monitor
import com.davils.kiro.ui.icons.lucide.Moon
import com.davils.kiro.ui.icons.lucide.Sun

internal val ColorScheme.icon: IconGraphic
    get() = when (this) {
        ColorScheme.System -> Lucide.Monitor
        ColorScheme.Light -> Lucide.Sun
        ColorScheme.Dark -> Lucide.Moon
    }

internal val ColorScheme.label: Message
    get() {
        val texts = EngineTexts.settings.appearance.scheme
        return when (this) {
            ColorScheme.System -> texts.system
            ColorScheme.Light -> texts.light
            ColorScheme.Dark -> texts.dark
        }
    }
