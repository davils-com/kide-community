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

package com.davils.kide.engine.core.presentation.composable.sidebar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.widget.MenuSidebarGroups
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarHeaderRow
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchField
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHits
import com.davils.kiro.ui.components.sidebar.search.rememberSidebarSearchState
import com.davils.kiro.ui.core.focus.focusRegion

@Composable
internal fun <T : Any> SearchedSidebar(
    menu: MenuTree,
    search: SidebarSearch<T>,
    modifier: Modifier = Modifier,
    isResizable: Boolean = false,
    toggle: (@Composable () -> Unit)? = null,
    onSearch: () -> Unit = {},
) {
    val state = rememberSidebarSearchState<T>()
    ShortcutHandler(search.shortcut) {
        onSearch()
        state.focus()
    }
    MenuSidebar(
        menu = menu,
        modifier = modifier.focusRegion(),
        collapsible = SidebarCollapsible.Icon,
        isResizable = isResizable,
        groups = MenuSidebarGroups.Collapsible,
        filter = { _: MenuNode -> false }.takeIf { search.isSearching },
        header = {
            val field = @Composable {
                SidebarSearchField(
                    query = search.query,
                    onQueryChange = search.onQueryChange,
                    state = state,
                    options = search.options,
                )
            }
            toggle?.let { leading -> SidebarHeaderRow(leading = leading, content = field) } ?: field()
        },
        empty = {
            SidebarSearchHits(
                hits = search.hits,
                query = search.query,
                state = state,
                onSelect = search.onSelect,
                options = search.options,
            )
        },
    )
}
