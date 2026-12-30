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

package com.davils.kide.engine.core.presentation.window.start.composable.project

import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.ArrowDown
import com.davils.kiro.ui.icons.lucide.ArrowUp
import com.davils.kiro.ui.icons.lucide.ArrowUpDown
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun ColumnHeading(title: Message, isDescending: Boolean?, onSort: () -> Unit) {
    val texts = EngineTexts.start.projects.order
    val order = isDescending?.let { isDown -> texts.descending.takeIf { isDown } ?: texts.ascending }
    val description = order?.text().orEmpty()
    val icon = isDescending?.let { isDown -> Lucide.ArrowDown.takeIf { isDown } ?: Lucide.ArrowUp }
    val spacing = Theme.current.spacing
    Button(
        onClick = onSort,
        modifier = Modifier.offset(x = -spacing(steps = 2.5f)).semantics { stateDescription = description },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.Sm,
    ) {
        Text(title.text())
        Icon(icon = icon ?: Lucide.ArrowUpDown, placement = IconPlacement.Trailing)
    }
}
