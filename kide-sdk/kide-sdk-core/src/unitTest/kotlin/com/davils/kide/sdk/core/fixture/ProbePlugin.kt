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
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.settings.SettingsOption
import com.davils.kide.sdk.core.settings.topic.SettingsTopic
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message

private val Modes: List<SettingsOption<ProbeMode>> =
    ProbeMode.entries.map { mode -> SettingsOption(value = mode, label = Message.of(mode.name)) }

private val Trigger: ShortcutAction = shortcutAction(id = "com.davils.probe.trigger", title = "Trigger") {
    binding(shortcut("P", KeyModifier.Alt))
}

internal class ProbePlugin(topic: SettingsTopic? = null) : Plugin<Probe>({
    val settings = settings(defaults = ProbeSettings(), title = Message.of("Probe"), topic = topic) {
        text(ProbeSettings::address, label = Message.of("Address")) { value -> copy(address = value) }
        number(ProbeSettings::timeout, label = Message.of("Timeout"), range = 1..60) { value -> copy(timeout = value) }
        toggle(ProbeSettings::isLoud, label = Message.of("Loud")) { value -> copy(isLoud = value) }
        choice(ProbeSettings::mode, label = Message.of("Mode"), options = Modes) { value -> copy(mode = value) }
    }
    start { Probe(scope = this, settings = settings.get()) }
    stop { probe -> probe.close() }

    val page = page(ProbeRoute, id = "home", title = Message.of("Probe")) { probe -> BasicText("${probe.triggered}") }
    menu(Menus.Main) { item(page, icon = IconKey("activity")) }
    shortcut(Trigger) { probe -> probe.trigger() }
})
