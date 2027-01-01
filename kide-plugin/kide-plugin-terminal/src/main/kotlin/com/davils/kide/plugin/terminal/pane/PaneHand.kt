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

package com.davils.kide.plugin.terminal.pane

import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.isAltPressed
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import com.davils.kide.plugin.terminal.input.PointerReader
import com.davils.kide.plugin.terminal.link.LinkFinder
import com.davils.kiro.platform.terminal.frame.FoundLink
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.input.InputWriter
import com.davils.kiro.platform.terminal.input.KeyPress
import com.davils.kiro.platform.terminal.input.MouseAction
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.platform.terminal.mode.MouseTracking
import com.davils.kiro.platform.terminal.mode.TerminalModes
import com.davils.kiro.ui.terminal.input.TerminalPointer
import com.davils.kiro.ui.terminal.input.TerminalPointerKind
import kotlin.math.abs

internal class PaneHand(private val pane: TerminalPane) {
    private val session = pane.session
    private val selecting = pane.selecting
    private var isSelecting: Boolean = false
    private var clicked: TerminalPlace? = null

    fun point(pointer: TerminalPointer): Boolean {
        val modes = pane.modes
        if (pointer.kind == TerminalPointerKind.Press) pane.steer(null)
        val isOwn = isSelecting || modes.mouse.tracking == MouseTracking.None || pointer.modifiers.isShiftPressed
        return when (isOwn) {
            true -> own(pointer)
            false -> report(PointerReader.action(pointer), modes)
        }
    }

    fun scroll(lines: Int, pointer: TerminalPointer) {
        val modes = pane.modes
        val isDown = lines > 0
        val isTold = modes.mouse.tracking != MouseTracking.None && !pointer.modifiers.isShiftPressed
        val key = TerminalKey.Down.takeIf { isDown } ?: TerminalKey.Up
        val isTurned = !isTold && modes.mouse.isScrollKeys
        if (isTold) repeat(abs(lines)) { report(PointerReader.wheel(pointer, isDown), modes) }
        if (isTurned) repeat(abs(lines)) { turn(KeyPress(key), modes) }
        if (!isTold && !isTurned) pane.scrollTo(pane.view.screen.top + lines)
    }

    private fun turn(press: KeyPress, modes: TerminalModes) {
        val text = InputWriter(modes).key(press) ?: return
        pane.send(text)
    }

    private fun report(action: MouseAction?, modes: TerminalModes): Boolean {
        val screen = pane.view.screen
        val inside = action?.let { found ->
            MouseAction(
                kind = found.kind,
                button = found.button,
                column = found.column.coerceIn(minimumValue = 0, maximumValue = maxOf(a = 0, b = screen.columns - 1)),
                row = found.row.coerceIn(minimumValue = 0, maximumValue = maxOf(a = 0, b = screen.lines.lastIndex)),
                x = found.x.coerceAtLeast(0),
                y = found.y.coerceAtLeast(0),
                modifiers = found.modifiers,
            )
        }
        inside?.let(InputWriter(modes)::mouse)?.let(pane::send)
        return true
    }

    private fun own(pointer: TerminalPointer): Boolean {
        val isMain = pointer.button == null || pointer.button == PointerButton.Primary
        if (!isMain) return other(pointer)
        when (pointer.kind) {
            TerminalPointerKind.Press -> press(pointer)
            TerminalPointerKind.Drag -> drag(pointer)
            TerminalPointerKind.Release -> release()
            TerminalPointerKind.Move -> pane.point(linkAt(pointer))
            TerminalPointerKind.Leave -> pane.point(null)
        }
        return true
    }

    private fun other(pointer: TerminalPointer): Boolean {
        val isMiddle = pointer.button == PointerButton.Tertiary
        val isPasting = isMiddle && pointer.kind == TerminalPointerKind.Press && !pane.options().isMac
        if (isPasting) pane.wish(PaneWish.Paste)
        return isMiddle
    }

    private fun press(pointer: TerminalPointer) {
        val link = linkAt(pointer)
        if (link != null) {
            pane.wish(PaneWish.Open(link.target))
            return
        }
        isSelecting = true
        val isPlain = pointer.clicks == 1 && !pointer.modifiers.isShiftPressed && !pointer.modifiers.isAltPressed
        clicked = placeOf(pointer).takeIf { isPlain && selecting.range == null }
        val isExtended = pointer.modifiers.isShiftPressed && selecting.range != null
        if (isExtended) selecting.extend(place = placeOf(pointer), edge = edgeOf(pointer))
        if (!isExtended) {
            selecting.begin(
                place = placeOf(pointer),
                edge = edgeOf(pointer),
                clicks = pointer.clicks,
                isBlock = pointer.modifiers.isAltPressed,
            )
        }
        pane.mark()
    }

    private fun drag(pointer: TerminalPointer) {
        if (!isSelecting) return
        val last = pane.view.screen.lines.lastIndex
        val beyond = pointer.row.takeIf { row -> row < 0 } ?: (pointer.row - last).coerceAtLeast(0)
        if (beyond != 0) pane.scrollTo(pane.view.screen.top + beyond)
        selecting.extend(place = placeOf(pointer), edge = edgeOf(pointer))
        pane.mark()
    }

    private fun release() {
        if (!isSelecting) return
        isSelecting = false
        clicked?.takeIf { selecting.range == null }?.let(pane.commands::moveTo)
        clicked = null
        val text = selecting.text?.takeIf { pane.options().isCopiedOnSelect }
        if (!text.isNullOrEmpty()) pane.wish(PaneWish.Copy(text))
    }

    private fun linkAt(pointer: TerminalPointer): FoundLink? {
        val modifiers = pointer.modifiers
        val isMac = pane.options().isMac
        val isAsked = modifiers.isMetaPressed.takeIf { isMac } ?: modifiers.isCtrlPressed
        if (!isAsked || !pane.options().areLinksOpened) return null
        return session.read { terminal -> LinkFinder.at(terminal, placeOf(pointer), pane.options().links) }
    }

    private fun placeOf(pointer: TerminalPointer): TerminalPlace = placeAt(pointer, pointer.column)

    private fun edgeOf(pointer: TerminalPointer): TerminalPlace {
        val half = 1.takeIf { pointer.isSecondHalf } ?: 0
        return placeAt(pointer, pointer.column + half)
    }

    private fun placeAt(pointer: TerminalPointer, column: Int): TerminalPlace {
        val screen = pane.view.screen
        val row = pointer.row.coerceIn(minimumValue = 0, maximumValue = maxOf(a = 0, b = screen.lines.lastIndex))
        return TerminalPlace(
            line = screen.top + row,
            column = column.coerceIn(minimumValue = 0, maximumValue = screen.columns),
        )
    }
}
