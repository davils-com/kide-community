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

package com.davils.kide.engine.core.fixture.plugin

import androidx.compose.foundation.text.BasicText
import com.davils.katalog.core.write
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.service.currentService
import com.davils.kide.sdk.core.settings.SettingsOption
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.flowOf
import kotlinx.io.bytestring.encodeToByteString

private val Sizes: List<SettingsOption<NoteSize>> =
    NoteSize.entries.map { size -> SettingsOption(value = size, label = Message.of(size.name)) }

internal class NotePlugin : Plugin<Note>({
    val settings = settings(defaults = NoteSettings(), title = Message.of("Settings of the note")) {
        text(NoteSettings::text, label = Message.of("Text of the note")) { value -> copy(text = value) }
        number(NoteSettings::lines, label = Message.of("Lines"), range = 1..9) { value -> copy(lines = value) }
        toggle(NoteSettings::isPinned, label = Message.of("Pinned"), hint = Message.of("It stays on top.")) { value ->
            copy(isPinned = value)
        }
        choice(NoteSettings::size, label = Message.of("Size"), options = Sizes) { value -> copy(size = value) }
        lines(NoteSettings::tags, label = Message.of("Tags")) { value -> copy(tags = value) }
        font(NoteSettings::font, label = Message.of("Typeface"), isFixedWidth = true) { value -> copy(font = value) }
        color(NoteSettings::tint, label = Message.of("Tint")) { value -> copy(tint = value) }
        items(
            property = NoteSettings::parts,
            label = Message.of("Parts"),
            add = Message.of("Add a part"),
            titleOf = NotePart::name,
            create = { NotePart() },
            change = { value -> copy(parts = value) },
        ) {
            text(NotePart::name, label = Message.of("Name")) { value -> copy(name = value) }
        }
    }
    services { single(close = Pin::close) { Pin(color = "pin") } }
    start {
        val config = settings.get()
        val _ = files.write(data.resolve("note.txt"), manifest.id.value.encodeToByteString())
        notices.show(Notice(title = Message.of("The note is there"), route = NoteRoute))
        Note(config.value.value.text)
    }

    val page = page(NoteRoute, id = "note", title = Message.of("Note")) { note -> BasicText(note.text) }
    val _ = toolWindow(
        route = PinsRoute,
        id = "pins",
        title = Message.of("Pinboard"),
        icon = IconKey("activity"),
        badge = { flowOf(Badge.Dot) },
    ) { note -> BasicText("${note.text} ${currentService<Pin>().color}") }
    menu(Menus.Main) { item(page) }
    projectTemplate(id = "notes", title = Message.of("Notes")) { note ->
        text(path = "notes/$name.md", text = note.text)
    }
    menuBar {
        into(MenuBarSection.ViewTools) {
            item(page)
            action(id = "pin", title = Message.of("Pin the note")) { note -> error("${note.text} has no pin") }
        }
    }
    tray { note -> item(label = note.text, onClick = {}) }
    inject(Slots.Projects.Section) { note ->
        val state = this.page.state.value
        BasicText("${note.text} of ${state.projects.size}")
    }
})
