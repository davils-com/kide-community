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

package com.davils.kide.engine.core.presentation.window.settings.composable.theme.editor

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.translation.text

private val ansiTexts: List<Message>
    get() {
        val texts = EngineTexts.settings.themes.terminalColor
        return listOf(
            texts.black,
            texts.red,
            texts.green,
            texts.yellow,
            texts.blue,
            texts.magenta,
            texts.cyan,
            texts.white,
        )
    }

private val otherTexts: Map<TerminalColor, Message>
    get() {
        val texts = EngineTexts.settings.themes.terminalColor
        return mapOf(
            TerminalColor.Background to texts.background,
            TerminalColor.Foreground to texts.foreground,
            TerminalColor.Cursor to texts.cursor,
            TerminalColor.CursorText to texts.cursorText,
            TerminalColor.Selection to texts.selection,
            TerminalColor.SelectionText to texts.selectionText,
        )
    }

internal val BaseColor.message: Message
    get() {
        val texts = EngineTexts.settings.themes.color
        return when (this) {
            BaseColor.Background -> texts.background
            BaseColor.Surface -> texts.surface
            BaseColor.Sunken -> texts.sunken
            BaseColor.Text -> texts.text
            BaseColor.Subtle -> texts.subtle
            BaseColor.Border -> texts.border
            BaseColor.Accent -> texts.accent
            BaseColor.OnAccent -> texts.onAccent
            BaseColor.Info -> texts.info
            BaseColor.Success -> texts.success
            BaseColor.Warning -> texts.warning
            BaseColor.Critical -> texts.critical
        }
    }

@Composable
internal fun nameOf(role: ColorRole): String {
    val base = BaseColor.entries.find { color -> color.role == role }
    val message = base?.message
    return message?.text() ?: role.path
}

@Composable
internal fun nameOf(color: TerminalColor): String {
    val texts = EngineTexts.settings.themes.terminalColor
    val position = TerminalColor.ansi.indexOf(color)
    val plain = (ansiTexts.getOrNull(position % ansiTexts.size) ?: otherTexts.getValue(color)).text()
    val bright = texts.bright(plain)
    return bright.text().takeIf { position >= ansiTexts.size } ?: plain
}
