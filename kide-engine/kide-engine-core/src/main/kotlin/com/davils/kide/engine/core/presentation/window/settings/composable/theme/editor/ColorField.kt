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

package com.davils.kide.engine.core.presentation.window.settings.composable.theme.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.colorpicker.ColorPicker
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.popover.Popover
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.color.toHex
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.RotateCcw

private val HEX_WIDTH: Dp = 112.dp

private const val PREFIX: String = "#"

private const val OPAQUE_DIGITS: Int = 6

private const val TRANSLUCENT_DIGITS: Int = 8

@Composable
internal fun ColorField(
    name: String,
    color: Color,
    isNamed: Boolean,
    onChange: (Color?) -> Unit,
    isAlphaAllowed: Boolean = false,
    isEnabled: Boolean = true,
    notes: @Composable () -> Unit = {},
) {
    val isTranslucent = isAlphaAllowed || color.alpha < 1f
    val look = Theme.current
    val texts = EngineTexts.settings.themes.editor
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(look.spacing(steps = 1f)),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(look.spacing(steps = 2f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Swatch(
                name = name,
                color = color,
                isAlphaAllowed = isTranslucent,
                isEnabled = isEnabled,
                onChange = onChange,
            )
            Text(text = name, modifier = Modifier.weight(1f), style = smallText())
            HexInput(
                name = name,
                color = color,
                isAlphaAllowed = isTranslucent,
                isEnabled = isEnabled,
                onChange = onChange,
            )
            Button(
                onClick = { onChange(null) },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.IconSm,
                enabled = isNamed && isEnabled,
            ) {
                Icon(icon = Lucide.RotateCcw, contentDescription = texts.reset(name).text())
            }
        }
        notes()
    }
}

@Composable
private fun Swatch(
    name: String,
    color: Color,
    isAlphaAllowed: Boolean,
    isEnabled: Boolean,
    onChange: (Color?) -> Unit,
) {
    var isOpen by remember { mutableStateOf(false) }
    var picked by remember(color) { mutableStateOf(color) }
    val look = Theme.current
    val shape = RoundedCornerShape(look.radii.sm)
    val texts = EngineTexts.settings.themes.editor
    val label = texts.pick(name).text()
    val trigger: @Composable () -> Unit = {
        Button(
            onClick = { isOpen = !isOpen },
            modifier = Modifier.semantics { contentDescription = label },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconSm,
            enabled = isEnabled,
        ) {
            Box(
                modifier = Modifier
                    .size(look.spacing(steps = 6f))
                    .background(color = color, shape = shape)
                    .border(width = look.borders.thin, color = look.colors.stroke.field, shape = shape),
            )
        }
    }
    val onExpandedChange: (Boolean) -> Unit = { isShown ->
        isOpen = isShown
        if (!isShown && picked != color) onChange(picked)
    }
    Popover(expanded = isOpen, onExpandedChange = onExpandedChange, trigger = trigger) {
        ColorPicker(
            value = picked,
            onValueChange = { next -> picked = next },
            onValueCommit = { chosen -> onChange(chosen) },
            isAlphaAllowed = isAlphaAllowed,
        )
    }
}

@Composable
private fun HexInput(
    name: String,
    color: Color,
    isAlphaAllowed: Boolean,
    isEnabled: Boolean,
    onChange: (Color?) -> Unit,
) {
    var text by remember { mutableStateOf(color.toHex()) }
    val texts = EngineTexts.settings.themes.editor
    val label = texts.hex(name).text()
    LaunchedEffect(color) { if (colorOf(text, isAlphaAllowed) != color) text = color.toHex() }
    Input(
        value = text,
        onValueChange = { typed ->
            text = typed
            val chosen = colorOf(typed, isAlphaAllowed)
            if (chosen != null && chosen != color) onChange(chosen)
        },
        modifier = Modifier.width(HEX_WIDTH).semantics { contentDescription = label },
        enabled = isEnabled,
        isInvalid = colorOf(text, isAlphaAllowed) == null,
    )
}

private fun colorOf(text: String, isAlphaAllowed: Boolean): Color? {
    val digits = text.trim().removePrefix(PREFIX)
    val isTranslucent = isAlphaAllowed && digits.length == TRANSLUCENT_DIGITS
    return hexColor(digits).takeIf { isTranslucent || digits.length == OPAQUE_DIGITS }
}
