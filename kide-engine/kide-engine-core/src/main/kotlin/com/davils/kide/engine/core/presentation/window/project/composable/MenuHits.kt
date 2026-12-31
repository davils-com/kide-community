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
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHit
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun menuHitsOf(nodes: List<MenuNode>, path: List<String> = emptyList()): List<SidebarSearchHit<String>> =
    nodes.flatMap { node ->
        when (node) {
            is MenuNode.Item -> {
                listOf(hitOf(id = node.id, label = node.label, icon = node.icon, path = path)).filter { node.isEnabled }
            }

            is MenuNode.Action -> {
                listOf(hitOf(id = node.id, label = node.label, icon = node.icon, path = path)).filter { node.isEnabled }
            }

            is MenuNode.Group -> {
                menuHitsOf(nodes = node.children, path = path + node.label.text())
            }

            is MenuNode.Command, is MenuNode.Separator -> {
                emptyList()
            }
        }
    }

@Composable
private fun hitOf(id: String, label: Message, icon: IconKey?, path: List<String>): SidebarSearchHit<String> =
    SidebarSearchHit(
        value = id,
        label = label.text(),
        path = path,
        icon = icon?.let(IconResolver.Lucide::resolve),
    )
