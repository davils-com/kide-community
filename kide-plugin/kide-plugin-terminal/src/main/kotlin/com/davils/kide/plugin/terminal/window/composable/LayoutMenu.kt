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
import com.davils.kide.plugin.terminal.board.BoardHand
import com.davils.kide.plugin.terminal.board.PaneTools
import com.davils.kide.plugin.terminal.board.record.LayoutRecord
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.LayoutGrid
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlinx.coroutines.launch

@Composable
internal fun layoutMenu(layouts: List<LayoutRecord>, hand: BoardHand, tools: PaneTools): MenuScope.() -> Unit {
    val scope = rememberCoroutineScope()
    val texts = TerminalTexts.layout
    val title = texts.title.text()
    val save = texts.save.text()
    val remove = texts.remove.text()
    return {
        sub(label = title, icon = Lucide.LayoutGrid) {
            layouts.forEach { layout ->
                item(label = layout.name, onClick = { scope.launch { hand.arrange(layout) } }, key = layout.name)
            }
            if (layouts.isNotEmpty()) separator()
            item(label = save, onClick = tools::nameLayout)
            if (layouts.isNotEmpty()) {
                sub(label = remove) {
                    layouts.forEach { layout -> item(label = layout.name, onClick = { tools.removeLayout(layout) }) }
                }
            }
        }
    }
}
