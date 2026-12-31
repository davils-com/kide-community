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

package com.davils.kide.plugin.git

import com.davils.kide.plugin.git.changes.ChangesRoute
import com.davils.kide.plugin.git.changes.ChangesView
import com.davils.kide.plugin.git.overview.OverviewPage
import com.davils.kide.plugin.git.overview.OverviewRoute
import com.davils.kide.plugin.git.texts.GitTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.menu.IconKey

private val ICON: IconKey = IconKey("git-branch")

internal class GitPlugin : Plugin<Unit>({
    start {}
    val _ = toolWindow(
        route = ChangesRoute,
        id = "changes",
        title = GitTexts.title,
        icon = ICON,
        place = ToolWindowPlace.RightOnly,
    ) { ChangesView() }
    val overview = page(route = OverviewRoute, id = "overview", title = GitTexts.title) { OverviewPage() }
    menu(Menus.Main) { item(overview, icon = ICON) }
    menuBar { into(MenuBarSection.ViewTools) { item(overview, icon = ICON) } }
})
