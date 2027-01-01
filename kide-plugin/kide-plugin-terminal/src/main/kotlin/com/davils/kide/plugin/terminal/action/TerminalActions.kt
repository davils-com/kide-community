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
import com.davils.kiro.application.addon.shortcut.action.ShortcutContext
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutContext
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message

private const val ID: String = "com.davils.kide.terminal"

internal object TerminalActions {
    private val texts = TerminalTexts.action

    val Context: ShortcutContext = shortcutContext(id = ID, title = TerminalTexts.title, isLeading = true)

    val Show: ShortcutAction = shortcutAction(id = "$ID.show", title = TerminalTexts.tool.show) {
        binding(shortcut("F12", KeyModifier.Alt))
    }

    val Hide: ShortcutAction = action(name = "hide", title = TerminalTexts.tool.hide) {
        binding(shortcut("F12", KeyModifier.Alt))
    }

    val Copy: ShortcutAction = action(name = "copy", title = texts.copy) {
        binding(shortcut("C", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("C", KeyModifier.Meta))
    }

    val Paste: ShortcutAction = action(name = "paste", title = texts.paste) {
        binding(shortcut("V", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("V", KeyModifier.Meta))
    }

    val SelectAll: ShortcutAction = action(name = "select-all", title = texts.selectAll) {
        binding(shortcut("A", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("A", KeyModifier.Meta))
    }

    val Clear: ShortcutAction = action(name = "clear", title = texts.clear) {
        binding(shortcut("K", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("K", KeyModifier.Meta))
    }

    val Open: ShortcutAction = action(name = "open", title = texts.open) {
        binding(shortcut("T", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("T", KeyModifier.Meta))
    }

    val Close: ShortcutAction = action(name = "close", title = texts.close) {
        binding(shortcut("W", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("W", KeyModifier.Meta))
    }

    val SplitRight: ShortcutAction = action(name = "split-right", title = texts.splitRight) {
        binding(shortcut("D", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("D", KeyModifier.Meta))
    }

    val SplitDown: ShortcutAction = action(name = "split-down", title = texts.splitDown) {
        binding(shortcut("E", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("D", KeyModifier.Meta, KeyModifier.Shift))
    }

    val Zoom: ShortcutAction = action(name = "zoom", title = texts.zoom) {
        binding(shortcut("Enter", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("Enter", KeyModifier.Meta, KeyModifier.Shift))
    }

    val Next: ShortcutAction = action(name = "next", title = texts.next) {
        isRepeatable = true
        binding(shortcut("PageDown", KeyModifier.Control))
        apple(shortcut("RightBracket", KeyModifier.Meta, KeyModifier.Shift))
    }

    val Previous: ShortcutAction = action(name = "previous", title = texts.previous) {
        isRepeatable = true
        binding(shortcut("PageUp", KeyModifier.Control))
        apple(shortcut("LeftBracket", KeyModifier.Meta, KeyModifier.Shift))
    }

    val Larger: ShortcutAction = action(name = "larger", title = texts.larger) {
        isRepeatable = true
        binding(shortcut("Plus", KeyModifier.Primary))
        binding(shortcut("Equals", KeyModifier.Primary))
    }

    val Smaller: ShortcutAction = action(name = "smaller", title = texts.smaller) {
        isRepeatable = true
        binding(shortcut("Minus", KeyModifier.Primary))
    }

    val UsualSize: ShortcutAction = action(name = "usual-size", title = texts.usualSize) {
        binding(shortcut("0", KeyModifier.Primary))
    }

    val PageUp: ShortcutAction = action(name = "page-up", title = texts.pageUp) {
        isRepeatable = true
        binding(shortcut("PageUp", KeyModifier.Shift))
    }

    val PageDown: ShortcutAction = action(name = "page-down", title = texts.pageDown) {
        isRepeatable = true
        binding(shortcut("PageDown", KeyModifier.Shift))
    }

    val Top: ShortcutAction = action(name = "top", title = texts.top) {
        binding(shortcut("Home", KeyModifier.Shift))
    }

    val Bottom: ShortcutAction = action(name = "bottom", title = texts.bottom) {
        binding(shortcut("End", KeyModifier.Shift))
    }

    val PreviousCommand: ShortcutAction = action(name = "previous-command", title = texts.previousCommand) {
        isRepeatable = true
        binding(shortcut("Up", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("Up", KeyModifier.Meta))
    }

    val NextCommand: ShortcutAction = action(name = "next-command", title = texts.nextCommand) {
        isRepeatable = true
        binding(shortcut("Down", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("Down", KeyModifier.Meta))
    }

    val SelectOutput: ShortcutAction = action(name = "select-output", title = texts.selectOutput) {
        binding(shortcut("O", KeyModifier.Control, KeyModifier.Shift))
        apple(shortcut("A", KeyModifier.Meta, KeyModifier.Shift))
    }

    private fun action(name: String, title: Message, block: ShortcutActionBuilder.() -> Unit): ShortcutAction =
        shortcutAction(id = "$ID.$name", title = title, context = Context, block = block)
}
