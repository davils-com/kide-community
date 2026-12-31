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

package com.davils.kide.sdk.testing.internal

import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.translation.core.message.Message

private fun titleOf(menu: String): Message = Message.of(menu.replaceFirstChar(Char::uppercase))

private val LAST: List<String> = listOf(MenuBarSection.WindowTabs.menu, MenuBarSection.HelpAbout.menu)

internal val KideBar: Menu = menu(Menus.Bar) {
    val sections = MenuBarSection.entries.groupBy { section -> section.menu }
    val [last, first] = sections.toList().partition { [name, _] -> name in LAST }
    first.forEach { [name, places] ->
        group(label = titleOf(name), id = name) { places.forEach { place -> section(id = place.id) } }
    }
    section(id = MenuBarSection.MENUS)
    last.forEach { [name, places] ->
        group(label = titleOf(name), id = name) { places.forEach { place -> section(id = place.id) } }
    }
}
