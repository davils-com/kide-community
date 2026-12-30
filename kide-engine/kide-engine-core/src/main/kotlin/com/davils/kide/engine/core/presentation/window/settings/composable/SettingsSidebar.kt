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

package com.davils.kide.engine.core.presentation.window.settings.composable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.davils.kide.engine.core.domain.model.Heading
import com.davils.kide.engine.core.presentation.window.settings.SettingsWindowController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.menu.trailTo
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.widget.MenuSidebarGroups
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchField
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchFilter
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHit
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchHits
import com.davils.kiro.ui.components.sidebar.search.SidebarSearchOptions
import com.davils.kiro.ui.components.sidebar.search.rememberSidebarSearchState
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.core.translation.text
import kotlinx.coroutines.launch

private val SearchSettings: ShortcutAction =
    shortcutAction(id = "kide.settings.search", title = EngineTexts.settings.search.placeholder) {
        binding(shortcut("F", KeyModifier.Primary))
    }

private val SINGLE: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

@Composable
internal fun SettingsSidebar(menu: MenuTree, pages: PageRouter, controller: SettingsWindowController) {
    val window by controller.state.collectAsState()
    val state = window.search
    val nodes by menu.nodes.collectAsState()
    val scope = rememberCoroutineScope()
    val search = rememberSidebarSearchState<Heading>()
    val texts = EngineTexts.settings.search
    val options = SidebarSearchOptions<Heading>(
        filter = SidebarSearchFilter.none(),
        placeholder = texts.placeholder.text(),
        emptyText = texts.nothing.text(),
    )
    ShortcutHandler(SearchSettings) { search.focus() }
    MenuSidebar(
        menu = menu,
        modifier = Modifier.focusRegion(),
        collapsible = SidebarCollapsible.Icon,
        groups = MenuSidebarGroups.Collapsible,
        filter = { _: MenuNode -> false }.takeIf { state.isSearching },
        header = {
            SidebarSearchField(
                query = state.query,
                onQueryChange = controller::search,
                state = search,
                options = options,
            )
        },
        empty = {
            SidebarSearchHits(
                hits = state.hits.map { heading -> hitOf(heading = heading, nodes = nodes) },
                query = state.query,
                state = search,
                onSelect = { heading ->
                    controller.choose(heading)
                    scope.launch { val _ = pages.navigate(heading.route, SINGLE) }
                },
                options = options,
            )
        },
    )
}

@Composable
private fun hitOf(heading: Heading, nodes: List<MenuNode>): SidebarSearchHit<Heading> {
    val trail = nodes.trailTo { item -> item.route == heading.route }
    val item = trail.filterIsInstance<MenuNode.Item>().firstOrNull()
    val steps = trail.mapNotNull(::labelOf).filterNot { label -> heading.isTitle && label == item?.label }
    return SidebarSearchHit(
        value = heading,
        label = heading.text,
        path = steps.map { label -> label.text() },
        icon = item?.icon?.let(IconResolver.Lucide::resolve),
    )
}

private fun labelOf(node: MenuNode): Message? = when (node) {
    is MenuNode.Item -> node.label
    is MenuNode.Group -> node.label
    is MenuNode.Action, is MenuNode.Separator -> null
}
