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
import androidx.compose.runtime.rememberCoroutineScope
import com.davils.kide.plugin.terminal.action.TerminalActions
import com.davils.kide.plugin.terminal.board.BoardHand
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.shortcutTextOf
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ClipboardPaste
import com.davils.kiro.ui.icons.lucide.Columns2
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Eraser
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Maximize2
import com.davils.kiro.ui.icons.lucide.Rows2
import kotlinx.coroutines.launch

@Composable
internal fun paneMenu(pane: TerminalPane, hand: BoardHand, more: List<MenuScope.() -> Unit>): MenuScope.() -> Unit {
    val scope = rememberCoroutineScope()
    val copy = entryOf(TerminalActions.Copy, Lucide.Copy)
    val paste = entryOf(TerminalActions.Paste, Lucide.ClipboardPaste)
    val all = entryOf(TerminalActions.SelectAll)
    val output = entryOf(TerminalActions.SelectOutput)
    val clear = entryOf(TerminalActions.Clear, Lucide.Eraser)
    val right = entryOf(TerminalActions.SplitRight, Lucide.Columns2)
    val down = entryOf(TerminalActions.SplitDown, Lucide.Rows2)
    val zoom = entryOf(TerminalActions.Zoom, Lucide.Maximize2)
    val hasSelection = pane.selecting.range != null
    return {
        entry(copy, isEnabled = hasSelection) { scope.launch { hand.copy() } }
        entry(paste) { scope.launch { hand.paste(pane) } }
        entry(all) { hand.selectAll() }
        entry(output) { hand.selectOutput() }
        separator()
        entry(right) { scope.launch { hand.open(side = DockSide.End) } }
        entry(down) { scope.launch { hand.open(side = DockSide.Bottom) } }
        entry(zoom) { hand.zoom() }
        more.forEach { part ->
            separator()
            part()
        }
        separator()
        entry(clear) { hand.clear() }
    }
}

@Composable
internal fun entryOf(action: ShortcutAction, icon: IconGraphic? = null): MenuEntry =
    MenuEntry(label = action.title.text(), keys = shortcutTextOf(action), icon = icon)

internal fun MenuScope.entry(entry: MenuEntry, isEnabled: Boolean = true, onClick: () -> Unit) {
    item(label = entry.label, onClick = onClick, enabled = isEnabled, icon = entry.icon, shortcut = entry.keys)
}
