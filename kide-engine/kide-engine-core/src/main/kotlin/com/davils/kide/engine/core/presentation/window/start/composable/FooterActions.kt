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

package com.davils.kide.engine.core.presentation.window.start.composable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.ui.components.sidebar.SidebarMenu
import com.davils.kiro.ui.components.sidebar.SidebarMenuButton
import com.davils.kiro.ui.components.sidebar.SidebarMenuItem
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import kotlinx.coroutines.launch

@Composable
internal fun FooterActions(menu: MenuTree, isWide: Boolean) {
    val nodes by menu.nodes.collectAsState()
    val scope = rememberCoroutineScope()
    val actions = nodes.filterIsInstance<MenuNode.Action>()
    SidebarMenu {
        actions.forEach { action ->
            key(action.id) {
                val label = action.label.text()
                val icon = action.icon?.let(IconResolver.Lucide::resolve)
                SidebarMenuItem {
                    SidebarMenuButton(
                        onClick = { val _ = scope.launch { val _ = menu.run(action) } },
                        modifier = Modifier.semantics { contentDescription = label },
                        tooltip = label,
                    ) {
                        icon?.let { graphic -> Icon(icon = graphic, contentDescription = null) }
                        if (isWide) Text(text = label, maxLines = 1)
                    }
                }
            }
        }
    }
}
