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

package com.davils.kide.plugin.terminal.window.composable

import androidx.compose.runtime.Composable
import com.davils.kide.plugin.terminal.action.TerminalActions
import com.davils.kide.plugin.terminal.board.BoardHand
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.ui.components.docking.layout.DockSide

@Composable
internal fun TerminalKeys(hand: BoardHand) {
    ShortcutHandler(TerminalActions.Copy) { hand.copy() }
    ShortcutHandler(TerminalActions.Paste) { hand.paste() }
    ShortcutHandler(TerminalActions.SelectAll) { hand.selectAll() }
    ShortcutHandler(TerminalActions.Clear) { hand.clear() }
    ShortcutHandler(TerminalActions.Open) { hand.open() }
    ShortcutHandler(TerminalActions.Close) { hand.close() }
    ShortcutHandler(TerminalActions.SplitRight) { hand.open(side = DockSide.End) }
    ShortcutHandler(TerminalActions.SplitDown) { hand.open(side = DockSide.Bottom) }
    ShortcutHandler(TerminalActions.Zoom) { hand.zoom() }
    ShortcutHandler(TerminalActions.Next) { hand.turn(1) }
    ShortcutHandler(TerminalActions.Previous) { hand.turn(-1) }
    ShortcutHandler(TerminalActions.Larger) { hand.enlarge(1) }
    ShortcutHandler(TerminalActions.Smaller) { hand.enlarge(-1) }
    ShortcutHandler(TerminalActions.UsualSize) { hand.resetSize() }
    ShortcutHandler(TerminalActions.PageUp) { hand.page(-1) }
    ShortcutHandler(TerminalActions.PageDown) { hand.page(1) }
    ShortcutHandler(TerminalActions.PreviousCommand) { hand.turnCommand(isBack = true) }
    ShortcutHandler(TerminalActions.NextCommand) { hand.turnCommand(isBack = false) }
    ShortcutHandler(TerminalActions.SelectOutput) { hand.selectOutput() }
    ShortcutHandler(TerminalActions.Top) { hand.scroll(isTop = true) }
    ShortcutHandler(TerminalActions.Bottom) { hand.scroll(isTop = false) }
}
