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

package com.davils.kide.sdk.core.fixture

import androidx.compose.foundation.text.BasicText
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.map

private val Shred: ShortcutAction = shortcutAction(id = "com.davils.probe.shred", title = "Shred")

private const val DESK: String = "Desk"

private const val DRAWER: String = "Drawer"

private val ICON: IconKey = IconKey("inbox")

internal class DeskPlugin(desk: Desk) : Plugin<Desk>({
    start { desk }
    val page = page(ProbeRoute, id = "home", title = Message.of(DESK)) { _ -> BasicText(DESK) }
    val _ = toolWindow(
        route = ToolRoute,
        id = "drawer",
        title = Message.of(DRAWER),
        icon = ICON,
        place = ToolWindowPlace.Right,
    ) { _ -> BasicText(DRAWER) }
    shortcut(Shred) { found -> found.note("shred") }
    menuBar {
        into(MenuBarSection.ViewTools) {
            item(page, badge = { found -> found.papers.map { papers -> Badge.Count(papers.size) } })
            item(page, title = Message.of("Whole desk"), icon = ICON)
            item(ToolRoute, title = Message.of(DRAWER))
        }
        menu(id = "desk", title = Message.of(DESK)) {
            action(
                id = "sort",
                title = Message.of("Sort"),
                shortcut = shortcut("O", KeyModifier.Alt),
                isEnabled = { found -> found.opened },
            ) { found -> found.note("sort in ${project?.name.orEmpty()}") }
            toggle(id = "bold", title = Message.of("Bold"), isOn = { found -> found.bold }) { found, isOn ->
                found.bold.value = isOn
            }
            separator()
            command(Shred)
            group(title = Message.of("Color")) {
                listOf("red", "blue").forEach { name ->
                    choice(
                        id = name,
                        title = Message.of(name),
                        isSelected = { found -> found.color.map { color -> color == name } },
                        needsProject = false,
                    ) { found -> found.color.value = name }
                }
            }
            group(title = Message.of("Papers"), icon = ICON) {
                entries({ found -> found.papers }, limit = 2) { paper ->
                    action(id = "read", title = Message.of(paper)) { found -> found.note(paper) }
                }
            }
            action(id = "open", title = Message.of("Open"), needsProject = false) { found ->
                found.note("${open(ProbeRoute)} in $this")
            }
            action(id = "fail", title = Message.of("Fail")) { _ -> error("The secret of the user") }
            action(id = "weak", title = Message.of("Weak"), isEnabled = { found -> found.broken }) { _ -> }
        }
    }
})
