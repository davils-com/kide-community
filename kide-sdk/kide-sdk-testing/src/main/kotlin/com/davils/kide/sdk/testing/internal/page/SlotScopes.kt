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

package com.davils.kide.sdk.testing.internal.page

import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.slot.PageScope
import com.davils.kide.sdk.core.slot.ProjectRowScope
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kide.sdk.testing.page.TestPages

internal class SlotScopes(private val pages: TestPages) {
    fun of(slot: Slot<*>, access: PageAccess): List<Any> {
        val rows = rowsOf(access).takeIf { slot === Slots.Projects.Row }
        val page = scopesOf(access)[slot]
        return rows ?: listOfNotNull(page)
    }

    private fun rowsOf(access: PageAccess): List<Any> {
        val page = CalledProjectsPage(page = pages.projects, access = access)
        val shown = pages.projects.state.value.shown
        return shown.map { project -> ProjectRowScope(page = page, project = project) }
    }

    private fun scopesOf(access: PageAccess): Map<Slot<*>, PageScope<*>> {
        val projects = PageScope(CalledProjectsPage(page = pages.projects, access = access))
        val home = PageScope(CalledHomePage(page = pages.home, access = access))
        return mapOf(
            Slots.Projects.Toolbar to projects,
            Slots.Projects.Section to projects,
            Slots.NewProject.Section to PageScope(CalledNewProjectPage(page = pages.newProject, access = access)),
            Slots.Home.Toolbar to home,
            Slots.Home.Section to home,
            Slots.Appearance.Section to PageScope(CalledAppearancePage(page = pages.appearance, access = access)),
            Slots.Themes.Section to PageScope(CalledThemesPage(page = pages.themes, access = access)),
            Slots.Language.Section to PageScope(CalledLanguagePage(page = pages.language, access = access)),
            Slots.Log.Section to PageScope(CalledLogPage(page = pages.log, access = access)),
        )
    }
}
