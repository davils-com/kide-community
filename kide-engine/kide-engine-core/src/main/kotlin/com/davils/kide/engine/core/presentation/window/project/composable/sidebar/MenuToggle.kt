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

package com.davils.kide.engine.core.presentation.window.project.composable.sidebar

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.sidebar.SidebarTrigger
import com.davils.kiro.ui.components.sidebar.sidebarStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun MenuToggle(isOpen: Boolean) {
    val texts = EngineTexts.project.sidebar
    val collapse = texts.collapse.text()
    val label = collapse.takeIf { isOpen } ?: texts.expand.text()
    Tooltip(tooltip = { Text(label) }, placement = Placement(side = Side.End)) {
        SidebarTrigger(style = sidebarStyle().copy(toggleLabel = label))
    }
}
