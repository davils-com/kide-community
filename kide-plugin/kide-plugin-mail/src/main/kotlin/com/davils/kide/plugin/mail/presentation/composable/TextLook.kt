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

package com.davils.kide.plugin.mail.presentation.composable

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalTextStyle

@Composable
internal fun smallText(weight: FontWeight = FontWeight.Normal): TextStyle {
    val size = Theme.current.typography.scale.sm
    return LocalTextStyle.current.copy(fontSize = size.fontSize, lineHeight = size.lineHeight, fontWeight = weight)
}

@Composable
internal fun tinyText(weight: FontWeight = FontWeight.Normal): TextStyle {
    val size = Theme.current.typography.scale.xs
    return LocalTextStyle.current.copy(fontSize = size.fontSize, lineHeight = size.lineHeight, fontWeight = weight)
}

@Composable
internal fun headText(isLarge: Boolean = false): TextStyle {
    val scale = Theme.current.typography.scale
    val size = scale.xl.takeIf { isLarge } ?: scale.base
    return LocalTextStyle.current.copy(
        fontSize = size.fontSize,
        lineHeight = size.lineHeight,
        fontWeight = FontWeight.SemiBold,
    )
}
