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

package com.davils.kide.engine.core.presentation.window.settings.composable.form

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.presentation.window.settings.composable.theme.editor.ColorField
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.color.toHex

@Composable
internal fun ColorInput(label: String, color: String, isEnabled: Boolean, onChange: (color: String) -> Unit) {
    val chosen = hexColor(color)
    ColorField(
        name = label,
        color = chosen ?: Theme.current.colors.content.default,
        isNamed = chosen != null,
        onChange = { found -> onChange(found?.toHex().orEmpty()) },
        isEnabled = isEnabled,
    )
}
