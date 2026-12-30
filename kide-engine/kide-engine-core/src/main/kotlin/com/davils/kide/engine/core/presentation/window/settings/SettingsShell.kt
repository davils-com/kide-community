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

package com.davils.kide.engine.core.presentation.window.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.settings.composable.DraftBar
import com.davils.kide.engine.core.presentation.window.settings.composable.SettingsSidebar
import com.davils.kide.engine.core.presentation.window.settings.composable.form.LocalPageInset
import com.davils.kide.engine.core.presentation.window.settings.composable.search.LocalSearchedPage
import com.davils.kide.engine.core.presentation.window.settings.composable.search.SearchedPage
import com.davils.kide.engine.core.presentation.window.settings.controller.search.betterThan
import com.davils.kide.engine.core.presentation.window.settings.controller.search.shownOn
import com.davils.kide.engine.core.presentation.window.settings.controller.search.targetOn
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.shell.shellStyle
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.widget.MenuBreadcrumb
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text

private val WIDE: Dp = 640.dp

private val SINGLE: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal object SettingsShell : Shell {
    @Composable
    override fun ShellScope.Content() {
        val scope = this
        BoxWithConstraints(modifier = Modifier.background(shellStyle().background)) {
            scope.Pages(isWide = maxWidth >= WIDE)
        }
    }

    override fun toString(): String = "SettingsShell"
}

@Composable
private fun ShellScope.Pages(isWide: Boolean) {
    val tree = menu(Menus.Settings)
    val controller = window.controllerOf(window.kind) as? SettingsWindowController
    if (tree == null || controller == null) return Outlet(modifier = Modifier.focusRegion())
    val state = remember { SidebarState(isInitiallyOpen = isWide) }
    LaunchedEffect(isWide) { state.show(isWide) }
    SidebarProvider(state = state, isShortcutEnabled = false) {
        SettingsSidebar(menu = tree, pages = pages, controller = controller)
        SidebarInset { SearchedPages(menu = tree, controller = controller) }
    }
}

@Composable
private fun ShellScope.SearchedPages(menu: MenuTree, controller: SettingsWindowController) {
    val state by controller.state.collectAsState()
    val search = state.search
    val stack by pages.stack.collectAsState()
    val route = stack.page?.route
    val better = search.betterThan(route).takeUnless { state.draft.isChanged }
    val spacing = Theme.current.spacing
    val side = spacing(steps = 8f)
    val searched = SearchedPage(
        shown = search.shownOn(route),
        target = search.targetOn(route),
        onArrive = controller::arrive,
    )
    LaunchedEffect(better) { better?.let { found -> val _ = pages.navigate(found, SINGLE) } }
    Column(modifier = Modifier.fillMaxSize()) {
        MenuBreadcrumb(
            menu = menu,
            modifier = Modifier.padding(start = side, top = spacing(steps = 6f), end = side),
            root = EngineTexts.settings.title.text(),
        )
        CompositionLocalProvider(LocalSearchedPage provides searched) {
            DraftedPages(state = state, controller = controller)
        }
    }
}

@Composable
private fun ShellScope.DraftedPages(state: SettingsWindowState, controller: SettingsWindowController) {
    val density = LocalDensity.current
    var covered by remember { mutableIntStateOf(0) }
    val inset = with(density) { covered.toDp() }.takeIf { state.draft.isChanged } ?: 0.dp
    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalPageInset provides inset) {
            Outlet(modifier = Modifier.fillMaxSize().focusRegion(), isFocusMoved = !state.search.isSearching)
        }
        DraftBar(
            state = state,
            onApply = controller::apply,
            onReset = controller::discard,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { size -> covered = size.height }
                .padding(Theme.current.spacing(steps = 4f)),
        )
    }
}
