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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.PanelLeft
import com.davils.kiro.ui.icons.lucide.Undo2

@Composable
internal fun MenuToggle(menu: MenuTree, controller: ProjectController) {
    val nodes by menu.nodes.collectAsState()
    val state by controller.state.collectAsState()
    val texts = EngineTexts.project.sidebar
    val collapse = texts.collapse.text()
    val label = collapse.takeIf { state.isMenuOpen } ?: texts.expand.text()
    if (nodes.isEmpty()) return
    Button(
        onClick = controller::toggleMenu,
        modifier = Modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconSm,
    ) { Icon(icon = Lucide.PanelLeft, placement = IconPlacement.Inline) }
}

@Composable
internal fun ReturnButton(onReturn: () -> Unit) {
    Button(onClick = onReturn, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
        Icon(icon = Lucide.Undo2, placement = IconPlacement.Leading)
        Text(EngineTexts.project.back.text())
    }
}
