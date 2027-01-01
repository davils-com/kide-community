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

package com.davils.kide.plugin.terminal.mode

import com.davils.kiro.platform.terminal.input.TerminalKey

internal enum class MarkMove(val key: TerminalKey?, val sign: String) {
    Left(key = TerminalKey.Left, sign = "h"),
    Down(key = TerminalKey.Down, sign = "j"),
    Up(key = TerminalKey.Up, sign = "k"),
    Right(key = TerminalKey.Right, sign = "l"),
    LineStart(key = TerminalKey.Home, sign = "0"),
    LineEnd(key = TerminalKey.End, sign = "$"),
    PageUp(key = TerminalKey.PageUp, sign = "\u0002"),
    PageDown(key = TerminalKey.PageDown, sign = "\u0006"),
    First(key = null, sign = "g"),
    Last(key = null, sign = "G"),
    NextWord(key = null, sign = "w"),
    LastWord(key = null, sign = "b"),
    ;

    companion object {
        fun of(key: ModeKey): MarkMove? = entries.firstOrNull { move ->
            val isKey = move.key != null && move.key == key.key
            val isSign = key.key == null && move.sign == key.sign
            isKey || isSign
        }
    }
}
