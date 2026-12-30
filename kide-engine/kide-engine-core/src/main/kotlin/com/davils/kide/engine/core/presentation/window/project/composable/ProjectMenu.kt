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

package com.davils.kide.engine.core.presentation.window.project.composable

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

@Composable
internal fun ProjectMenu(controller: ProjectController, onShow: () -> Unit, onClose: () -> Unit) {
    val state by controller.state.collectAsState()
    var isOpen by remember { mutableStateOf(false) }
    val texts = EngineTexts.project
    val name = state.project?.name.orEmpty()
    val label = texts.menu(name).text()
    val show = texts.show.text()
    val close = texts.close.text()
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { isExpanded -> isOpen = isExpanded },
        trigger = {
            Button(
                onClick = { isOpen = !isOpen },
                modifier = Modifier.semantics { contentDescription = label },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Sm,
            ) {
                Text(name)
                Icon(icon = Lucide.ChevronDown, placement = IconPlacement.Trailing)
            }
        },
    ) {
        item(label = show, onClick = onShow, icon = Lucide.FolderOpen)
        item(label = close, onClick = onClose, icon = Lucide.X)
    }
}
