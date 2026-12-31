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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.davils.kide.engine.core.presentation.composable.sidebar.SearchedSidebar
import com.davils.kide.engine.core.presentation.composable.sidebar.SidebarSearch
import com.davils.kide.engine.core.presentation.window.project.composable.menuHitsOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchOptions
import com.davils.kiro.ui.core.translation.text
import kotlinx.coroutines.launch

private val SearchMenu: ShortcutAction =
    shortcutAction(id = "kide.project.search", title = EngineTexts.project.search.placeholder) {
        binding(shortcut("P", KeyModifier.Primary))
    }

@Composable
internal fun ProjectSidebar(menu: MenuTree, nodes: List<MenuNode>, isOpen: Boolean, onSearch: () -> Unit) {
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("") }
    val texts = EngineTexts.project.search
    val search = SidebarSearch(
        query = query,
        hits = menuHitsOf(nodes),
        options = SidebarSearchOptions(placeholder = texts.placeholder.text(), emptyText = texts.nothing.text()),
        shortcut = SearchMenu,
        onQueryChange = { typed -> query = typed },
        onSelect = { id ->
            query = ""
            scope.launch { menu.take(id) }
        },
    )
    SearchedSidebar(
        menu = menu,
        search = search,
        isResizable = true,
        toggle = { MenuToggle(isOpen) },
        onSearch = onSearch,
    )
}

internal suspend fun MenuTree.take(id: String) {
    val node = nodeOf(nodes = nodes.value, id = id)
    if (node is MenuNode.Item) select(node)
    if (node is MenuNode.Action) run(node)
}

private fun nodeOf(nodes: List<MenuNode>, id: String): MenuNode? = nodes.firstNotNullOfOrNull { node ->
    val children = (node as? MenuNode.Group)?.children.orEmpty()
    node.takeIf { found -> found.id == id } ?: nodeOf(nodes = children, id = id)
}
