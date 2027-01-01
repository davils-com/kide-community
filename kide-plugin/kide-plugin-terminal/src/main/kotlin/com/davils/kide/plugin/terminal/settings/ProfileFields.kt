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

package com.davils.kide.plugin.terminal.settings

import com.davils.kide.plugin.terminal.look.LookChoice
import com.davils.kide.plugin.terminal.profile.TerminalProfile
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.sdk.core.settings.SettingsOption
import com.davils.kide.sdk.core.settings.SettingsPageBuilder
import com.davils.kiro.translation.core.message.Message

internal fun SettingsPageBuilder<TerminalOptions>.profileFields() {
    val texts = TerminalTexts.setting
    text(TerminalOptions::defaultProfile, label = texts.standard.label, hint = texts.standard.hint) { value ->
        copy(defaultProfile = value)
    }
    items(
        property = TerminalOptions::profiles,
        label = texts.profile.label,
        add = texts.profile.add,
        hint = texts.profile.hint,
        titleOf = TerminalProfile::name,
        create = ::freshProfile,
        change = { value -> copy(profiles = value) },
    ) {
        programFields()
        lookFields()
    }
}

internal fun SettingsPageBuilder<TerminalOptions>.snippetFields() {
    val texts = TerminalTexts.setting.snippet
    items(
        property = TerminalOptions::snippets,
        label = texts.label,
        add = texts.add,
        hint = texts.hint,
        titleOf = Snippet::name,
        create = { _ -> Snippet(name = "", text = "") },
        change = { value -> copy(snippets = value) },
    ) {
        text(Snippet::name, label = texts.name) { value -> copy(name = value) }
        text(Snippet::text, label = texts.text) { value -> copy(text = value) }
        toggle(Snippet::isRun, label = texts.run) { value -> copy(isRun = value) }
    }
}

private fun SettingsPageBuilder<TerminalProfile>.programFields() {
    val texts = TerminalTexts.setting.profile
    text(TerminalProfile::name, label = texts.name) { value -> copy(name = value) }
    text(TerminalProfile::shell, label = texts.shell.label, hint = texts.shell.hint) { value -> copy(shell = value) }
    lines(TerminalProfile::arguments, label = texts.arguments.label, hint = texts.arguments.hint) { value ->
        copy(arguments = value)
    }
    text(TerminalProfile::folder, label = texts.folder.label, hint = texts.folder.hint) { value ->
        copy(folder = value)
    }
}

private fun SettingsPageBuilder<TerminalProfile>.lookFields() {
    val texts = TerminalTexts.setting.profile
    choice(
        property = TerminalProfile::look,
        label = texts.look.label,
        hint = texts.look.hint,
        options = listOf(
            SettingsOption(LookChoice.Kide, texts.look.kide),
            SettingsOption(LookChoice.Alacritty, Message.of("Alacritty")),
            SettingsOption(LookChoice.Ghostty, Message.of("Ghostty")),
            SettingsOption(LookChoice.Kitty, Message.of("Kitty")),
            SettingsOption(LookChoice.Konsole, Message.of("Konsole")),
            SettingsOption(LookChoice.WindowsTerminal, Message.of("Windows Terminal")),
        ),
    ) { value -> copy(look = value) }
    lines(TerminalProfile::folders, label = texts.folders.label, hint = texts.folders.hint) { value ->
        copy(folders = value)
    }
    lines(TerminalProfile::hosts, label = texts.hosts.label, hint = texts.hosts.hint) { value ->
        copy(hosts = value)
    }
}

private fun freshProfile(profiles: List<TerminalProfile>): TerminalProfile {
    val taken = profiles.map(TerminalProfile::id).toSet()
    val ids = generateSequence(1, Int::inc).map { number -> "profile-$number" }
    return TerminalProfile(ids.first { id -> id !in taken })
}
