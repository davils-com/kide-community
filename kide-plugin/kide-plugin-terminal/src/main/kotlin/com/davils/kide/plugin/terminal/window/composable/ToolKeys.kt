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
import com.davils.kide.plugin.terminal.action.ToolActions
import com.davils.kide.plugin.terminal.board.PaneTools
import com.davils.kide.plugin.terminal.save.SaveFormat
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler

@Composable
internal fun ToolKeys(tools: PaneTools) {
    ShortcutHandler(ToolActions.Find) { tools.find() }
    ShortcutHandler(ToolActions.FindOlder) { tools.turn(-1) }
    ShortcutHandler(ToolActions.FindNewer) { tools.turn(1) }
    ShortcutHandler(ToolActions.Mark) { tools.mark() }
    ShortcutHandler(ToolActions.ChooseLink) { tools.chooseLink() }
    ShortcutHandler(ToolActions.Bookmark) { tools.bookmark() }
    ShortcutHandler(ToolActions.LastBookmark) { tools.turnBookmark(isBack = true) }
    ShortcutHandler(ToolActions.NextBookmark) { tools.turnBookmark(isBack = false) }
    ShortcutHandler(ToolActions.Rename) { tools.rename() }
    ShortcutHandler(ToolActions.Lock) { tools.lock() }
    ShortcutHandler(ToolActions.Share) { tools.share() }
    ShortcutHandler(ToolActions.SaveText) { tools.save(SaveFormat.Text) }
    ShortcutHandler(ToolActions.Record) { tools.record() }
    ShortcutHandler(ToolActions.SaveHtml) { tools.save(SaveFormat.Html) }
}
