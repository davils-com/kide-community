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

package com.davils.kide.plugin.terminal.input

import androidx.compose.ui.input.key.Key
import com.davils.kiro.platform.terminal.input.TerminalKey

internal object KeyNames {
    private val moving: Map<Key, TerminalKey> = mapOf(
        Key.DirectionUp to TerminalKey.Up,
        Key.DirectionDown to TerminalKey.Down,
        Key.DirectionLeft to TerminalKey.Left,
        Key.DirectionRight to TerminalKey.Right,
        Key.NumPadDirectionUp to TerminalKey.Up,
        Key.NumPadDirectionDown to TerminalKey.Down,
        Key.NumPadDirectionLeft to TerminalKey.Left,
        Key.NumPadDirectionRight to TerminalKey.Right,
        Key.MoveHome to TerminalKey.Home,
        Key.MoveEnd to TerminalKey.End,
        Key.PageUp to TerminalKey.PageUp,
        Key.PageDown to TerminalKey.PageDown,
        Key.Insert to TerminalKey.Insert,
        Key.Delete to TerminalKey.Delete,
    )

    private val acting: Map<Key, TerminalKey> = mapOf(
        Key.Enter to TerminalKey.Enter,
        Key.Tab to TerminalKey.Tab,
        Key.Backspace to TerminalKey.Backspace,
        Key.Escape to TerminalKey.Escape,
        Key.Menu to TerminalKey.Menu,
        Key.Break to TerminalKey.Pause,
        Key.PrintScreen to TerminalKey.PrintScreen,
        Key.CapsLock to TerminalKey.CapsLock,
        Key.ScrollLock to TerminalKey.ScrollLock,
        Key.NumLock to TerminalKey.NumLock,
    )

    private val functions: Map<Key, TerminalKey> = mapOf(
        Key.F1 to TerminalKey.F1,
        Key.F2 to TerminalKey.F2,
        Key.F3 to TerminalKey.F3,
        Key.F4 to TerminalKey.F4,
        Key.F5 to TerminalKey.F5,
        Key.F6 to TerminalKey.F6,
        Key.F7 to TerminalKey.F7,
        Key.F8 to TerminalKey.F8,
        Key.F9 to TerminalKey.F9,
        Key.F10 to TerminalKey.F10,
        Key.F11 to TerminalKey.F11,
        Key.F12 to TerminalKey.F12,
    )

    private val keypad: Map<Key, TerminalKey> = mapOf(
        Key.NumPad0 to TerminalKey.Keypad0,
        Key.NumPad1 to TerminalKey.Keypad1,
        Key.NumPad2 to TerminalKey.Keypad2,
        Key.NumPad3 to TerminalKey.Keypad3,
        Key.NumPad4 to TerminalKey.Keypad4,
        Key.NumPad5 to TerminalKey.Keypad5,
        Key.NumPad6 to TerminalKey.Keypad6,
        Key.NumPad7 to TerminalKey.Keypad7,
        Key.NumPad8 to TerminalKey.Keypad8,
        Key.NumPad9 to TerminalKey.Keypad9,
        Key.NumPadDot to TerminalKey.KeypadDecimal,
        Key.NumPadDivide to TerminalKey.KeypadDivide,
        Key.NumPadMultiply to TerminalKey.KeypadMultiply,
        Key.NumPadSubtract to TerminalKey.KeypadSubtract,
        Key.NumPadAdd to TerminalKey.KeypadAdd,
        Key.NumPadEnter to TerminalKey.KeypadEnter,
        Key.NumPadEquals to TerminalKey.KeypadEqual,
    )

    private val modifiers: Map<Key, TerminalKey> = mapOf(
        Key.ShiftLeft to TerminalKey.ShiftLeft,
        Key.ShiftRight to TerminalKey.ShiftRight,
        Key.CtrlLeft to TerminalKey.ControlLeft,
        Key.CtrlRight to TerminalKey.ControlRight,
        Key.AltLeft to TerminalKey.AltLeft,
        Key.AltRight to TerminalKey.AltRight,
        Key.MetaLeft to TerminalKey.SuperLeft,
        Key.MetaRight to TerminalKey.SuperRight,
    )

    private val named: Map<Key, TerminalKey> = moving + acting + functions + keypad + modifiers

    fun of(key: Key): TerminalKey? = named[key]
}
