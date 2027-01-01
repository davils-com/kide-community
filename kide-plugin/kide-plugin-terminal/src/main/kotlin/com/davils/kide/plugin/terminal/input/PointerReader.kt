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

import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.isAltPressed
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import com.davils.kiro.platform.terminal.input.KeyModifiers
import com.davils.kiro.platform.terminal.input.MouseAction
import com.davils.kiro.platform.terminal.input.MouseButton
import com.davils.kiro.platform.terminal.input.MouseKind
import com.davils.kiro.ui.terminal.input.TerminalPointer
import com.davils.kiro.ui.terminal.input.TerminalPointerKind

internal object PointerReader {
    private val buttons: Map<PointerButton, MouseButton> = mapOf(
        PointerButton.Primary to MouseButton.Left,
        PointerButton.Secondary to MouseButton.Right,
        PointerButton.Tertiary to MouseButton.Middle,
        PointerButton.Back to MouseButton.Back,
        PointerButton.Forward to MouseButton.Forward,
    )

    private val kinds: Map<TerminalPointerKind, MouseKind> = mapOf(
        TerminalPointerKind.Press to MouseKind.Press,
        TerminalPointerKind.Release to MouseKind.Release,
        TerminalPointerKind.Drag to MouseKind.Move,
        TerminalPointerKind.Move to MouseKind.Move,
    )

    fun action(pointer: TerminalPointer): MouseAction? {
        val kind = kinds[pointer.kind] ?: return null
        return actionOf(pointer = pointer, kind = kind, button = pointer.button?.let(buttons::get))
    }

    fun wheel(pointer: TerminalPointer, isDown: Boolean): MouseAction {
        val button = MouseButton.WheelDown.takeIf { isDown } ?: MouseButton.WheelUp
        return actionOf(pointer = pointer, kind = MouseKind.Press, button = button)
    }

    private fun actionOf(pointer: TerminalPointer, kind: MouseKind, button: MouseButton?): MouseAction = MouseAction(
        kind = kind,
        button = button,
        column = pointer.column,
        row = pointer.row,
        x = pointer.position.x.toInt(),
        y = pointer.position.y.toInt(),
        modifiers = modifiersOf(pointer),
    )

    private fun modifiersOf(pointer: TerminalPointer): KeyModifiers = KeyModifiers(
        isShift = pointer.modifiers.isShiftPressed,
        isAlt = pointer.modifiers.isAltPressed,
        isControl = pointer.modifiers.isCtrlPressed,
        isSuper = pointer.modifiers.isMetaPressed,
    )
}
