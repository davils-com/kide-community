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

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.translation.core.search.TextSearch
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHit
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchOptions

internal class SidebarSearch<T : Any>(
    val query: String,
    val hits: List<SidebarSearchHit<T>>,
    val options: SidebarSearchOptions<T>,
    val shortcut: ShortcutAction,
    val onQueryChange: (String) -> Unit,
    val onSelect: (T) -> Unit,
) {
    private val search: TextSearch = TextSearch(query)

    val isSearching: Boolean get() = !search.isEmpty
}
