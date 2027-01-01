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

import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.sdk.core.settings.SettingsOption
import com.davils.kide.sdk.core.settings.SettingsPageBuilder

internal fun SettingsPageBuilder<TerminalOptions>.terminalFields() {
    val texts = TerminalTexts.setting
    profileFields()
    font(
        property = TerminalOptions::fontFamily,
        label = texts.font.label,
        hint = texts.font.hint,
        isFixedWidth = true,
    ) { value -> copy(fontFamily = value) }
    number(TerminalOptions::fontSize, label = texts.size, range = SIZES) { value -> copy(fontSize = value) }
    toggle(TerminalOptions::hasLigatures, label = texts.ligatures) { value -> copy(hasLigatures = value) }
    choice(
        property = TerminalOptions::cursor,
        label = texts.cursor.label,
        options = listOf(
            SettingsOption(CursorChoice.Block, texts.cursor.block),
            SettingsOption(CursorChoice.Underline, texts.cursor.underline),
            SettingsOption(CursorChoice.Bar, texts.cursor.bar),
        ),
    ) { value -> copy(cursor = value) }
    toggle(TerminalOptions::isCursorBlinking, label = texts.blink) { value -> copy(isCursorBlinking = value) }
    number(
        property = TerminalOptions::historyLines,
        label = texts.history.label,
        hint = texts.history.hint,
        range = HISTORY,
    ) { value -> copy(historyLines = value) }
    toggle(TerminalOptions::isCopiedOnSelect, label = texts.copy) { value -> copy(isCopiedOnSelect = value) }
    toggle(TerminalOptions::isOptionAlt, label = texts.option.label, hint = texts.option.hint) { value ->
        copy(isOptionAlt = value)
    }
    toggle(TerminalOptions::isIntegrated, label = texts.integration.label, hint = texts.integration.hint) { value ->
        copy(isIntegrated = value)
    }
    toggle(TerminalOptions::isPictureShown, label = texts.picture.label, hint = texts.picture.hint) { value ->
        copy(isPictureShown = value)
    }
    number(
        property = TerminalOptions::noticeSeconds,
        label = texts.notice.label,
        hint = texts.notice.hint,
        range = NOTICE,
    ) { value -> copy(noticeSeconds = value) }
    snippetFields()
    safetyFields()
}

private fun SettingsPageBuilder<TerminalOptions>.safetyFields() {
    val texts = TerminalTexts.setting
    toggle(TerminalOptions::isPasteAsked, label = texts.paste.label, hint = texts.paste.hint) { value ->
        copy(isPasteAsked = value)
    }
    toggle(TerminalOptions::isCloseAsked, label = texts.close) { value -> copy(isCloseAsked = value) }
    choice(
        property = TerminalOptions::clipboard,
        label = texts.clipboard.label,
        hint = texts.clipboard.hint,
        options = listOf(
            SettingsOption(ClipboardChoice.Ask, texts.clipboard.ask),
            SettingsOption(ClipboardChoice.Allow, texts.clipboard.allow),
            SettingsOption(ClipboardChoice.Forbid, texts.clipboard.forbid),
        ),
    ) { value -> copy(clipboard = value) }
    toggle(TerminalOptions::areLinksOpened, label = texts.link) { value -> copy(areLinksOpened = value) }
    toggle(TerminalOptions::isSavable, label = texts.save) { value -> copy(isSavable = value) }
    toggle(TerminalOptions::isRecordable, label = texts.record) { value -> copy(isRecordable = value) }
    lines(TerminalOptions::allowedShells, label = texts.shells.label, hint = texts.shells.hint) { value ->
        copy(allowedShells = value)
    }
}
