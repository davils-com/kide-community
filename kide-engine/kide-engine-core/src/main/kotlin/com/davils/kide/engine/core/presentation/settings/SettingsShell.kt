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

package com.davils.kide.engine.core.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.addon.navigation.shell.shellStyle
import com.davils.kiro.application.addon.navigation.widget.MenuBreadcrumb
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.widget.MenuSidebarGroups
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.sidebar.SidebarInset
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text

private val WIDE: Dp = 640.dp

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
    val state = remember { SidebarState(isInitiallyOpen = isWide) }
    LaunchedEffect(isWide) { state.show(isWide) }
    SidebarProvider(state = state, isShortcutEnabled = false) {
        tree?.let { menu ->
            MenuSidebar(
                menu = menu,
                modifier = Modifier.focusRegion(),
                collapsible = SidebarCollapsible.Icon,
                groups = MenuSidebarGroups.Collapsible,
            )
        }
        SidebarInset {
            tree?.let { menu -> Place(menu) }
            Outlet(modifier = Modifier.fillMaxWidth().weight(1f).focusRegion())
        }
    }
}

@Composable
private fun Place(menu: MenuTree) {
    val spacing = Theme.current.spacing
    val side = spacing(steps = 8f)
    MenuBreadcrumb(
        menu = menu,
        modifier = Modifier.padding(start = side, top = spacing(steps = 6f), end = side),
        root = EngineTexts.settings.title.text(),
    )
}
