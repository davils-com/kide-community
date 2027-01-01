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

package com.davils.kide.plugin.terminal.action

import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.ShortcutActionBuilder
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message

private const val ID: String = "com.davils.kide.terminal"

internal object ToolActions {
    private val texts = TerminalTexts.tool

    val Find: ShortcutAction = action(name = "find", title = texts.find) {
        binding(shortcut("F", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("F", KeyModifier.Meta))
    }

    val FindNewer: ShortcutAction = action(name = "find-newer", title = texts.findNewer) {
        isRepeatable = true
        binding(shortcut("F3", KeyModifier.Alt, KeyModifier.Shift))
        apple(shortcut("G", KeyModifier.Meta, KeyModifier.Shift))
    }

    val FindOlder: ShortcutAction = action(name = "find-older", title = texts.findOlder) {
        isRepeatable = true
        binding(shortcut("F3", KeyModifier.Alt))
        apple(shortcut("G", KeyModifier.Meta))
    }

    val Mark: ShortcutAction = action(name = "mark", title = texts.mark) {
        binding(shortcut("M", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("M", KeyModifier.Meta, KeyModifier.Shift))
    }

    val ChooseLink: ShortcutAction = action(name = "choose-link", title = texts.chooseLink) {
        binding(shortcut("L", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("L", KeyModifier.Meta, KeyModifier.Shift))
    }

    val Bookmark: ShortcutAction = action(name = "bookmark", title = texts.bookmark) {
        binding(shortcut("B", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("B", KeyModifier.Meta))
    }

    val LastBookmark: ShortcutAction = action(name = "last-bookmark", title = texts.lastBookmark) {
        isRepeatable = true
        binding(shortcut("PageUp", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("Up", KeyModifier.Meta, KeyModifier.Shift))
    }

    val NextBookmark: ShortcutAction = action(name = "next-bookmark", title = texts.nextBookmark) {
        isRepeatable = true
        binding(shortcut("PageDown", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("Down", KeyModifier.Meta, KeyModifier.Shift))
    }

    val Rename: ShortcutAction = action(name = "rename", title = texts.rename)

    val Lock: ShortcutAction = action(name = "lock", title = texts.lock)

    val Share: ShortcutAction = action(name = "share", title = texts.share)

    val SaveText: ShortcutAction = action(name = "save-text", title = texts.saveText)

    val SaveHtml: ShortcutAction = action(name = "save-html", title = texts.saveHtml)

    val Record: ShortcutAction = action(name = "record", title = texts.record)

    private fun action(name: String, title: Message, block: ShortcutActionBuilder.() -> Unit = {}): ShortcutAction =
        shortcutAction(id = "$ID.$name", title = title, context = TerminalActions.Context, block = block)
}
