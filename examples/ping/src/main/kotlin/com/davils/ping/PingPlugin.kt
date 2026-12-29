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

package com.davils.ping

import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message

private val PingNow = shortcutAction(id = "com.davils.ping.now", title = "Ping") {
    binding(shortcut("P", KeyModifier.Primary, KeyModifier.Alt))
}

class PingPlugin : Plugin<Ping>({
    val settings = settings(defaults = PingSettings(), title = Message.of("Ping")) {
        text(PingSettings::answer, label = Message.of("Answer")) { value -> copy(answer = value) }
        number(PingSettings::pause, label = Message.of("Milliseconds to wait"), range = 0..5_000) { value ->
            copy(pause = value)
        }
    }

    start { Ping(kide = this, settings = settings.get()) }

    val page = page(PingRoute, id = "ping", title = Message.of("Ping")) { ping -> PingPage(ping) }
    menu(Menus.Main) { item(page, icon = IconKey("activity")) }
    shortcut(PingNow) { ping -> ping.start() }
    projectTemplate(
        id = "notes",
        title = Message.of("Ping notes"),
        description = Message.of("A folder for what answered, with a README."),
        icon = IconKey("activity"),
    ) { _ -> text("README.md", "# $name\n\nWhat answered, and how fast.\n") }
    tray { ping -> item(label = "Ping", onClick = ping::start) }
})
