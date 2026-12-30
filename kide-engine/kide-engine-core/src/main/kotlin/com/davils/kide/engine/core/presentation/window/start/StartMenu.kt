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

package com.davils.kide.engine.core.presentation.window.start

import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.route.Destination

internal val StartFooter: MenuKey = menuKey(id = "start.footer")

internal fun startMenu(projects: Destination<*, *>): Menu =
    menu(Menus.Start) { item(destination = projects, icon = IconKey("folder")) }

internal fun pluginsEntry(onOpen: suspend () -> Unit): Menu = menu(Menus.Start) {
    action(id = "kide.start.plugins", label = EngineTexts.settings.topic.plugins, icon = IconKey("blocks")) { onOpen() }
}

internal fun settingsEntry(onOpen: suspend () -> Unit): Menu = menu(StartFooter) {
    action(id = "kide.start.settings", label = EngineTexts.settings.title, icon = IconKey("settings")) { onOpen() }
}
