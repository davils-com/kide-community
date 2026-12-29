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

private val CheckNow = shortcutAction(id = "com.davils.ping.check", title = "Check the address") {
    binding(shortcut("P", KeyModifier.Primary, KeyModifier.Alt))
}

class PingPlugin : Plugin<Ping>({
    val settings = settings(defaults = PingSettings(), title = Message.of("Ping")) {
        text(PingSettings::address, label = Message.of("Address")) { value -> copy(address = value) }
        number(PingSettings::timeout, label = Message.of("Seconds to wait"), range = 1..60) { value ->
            copy(timeout = value)
        }
    }

    start { Ping(kide = this, settings = settings.get()) }

    val page = page(PingRoute, id = "ping", title = Message.of("Ping")) { ping -> PingPage(ping) }
    menu(Menus.Main) { item(page, icon = IconKey("activity")) }
    shortcut(CheckNow) { ping -> ping.start() }
})
