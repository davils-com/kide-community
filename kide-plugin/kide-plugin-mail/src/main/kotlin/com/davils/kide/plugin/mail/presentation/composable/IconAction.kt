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
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic

@Composable
internal fun IconAction(
    label: Message,
    icon: IconGraphic,
    onClick: () -> Unit,
    isEnabled: Boolean = true,
    isLabelled: Boolean = false,
    variant: ButtonVariant = ButtonVariant.Ghost,
) {
    val name = label.text()
    if (isLabelled) {
        return Button(onClick = onClick, variant = variant, size = ButtonSize.Sm, enabled = isEnabled) {
            Icon(icon, contentDescription = null)
            Text(text = name, maxLines = 1)
        }
    }
    Tooltip(tooltip = { Text(name) }) {
        Button(onClick = onClick, variant = variant, size = ButtonSize.IconSm, enabled = isEnabled) {
            Icon(icon, contentDescription = name)
        }
    }
}
