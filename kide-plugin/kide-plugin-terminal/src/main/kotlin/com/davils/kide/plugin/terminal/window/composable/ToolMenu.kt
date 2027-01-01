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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.davils.kide.plugin.terminal.action.ToolActions
import com.davils.kide.plugin.terminal.board.PaneTools
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.save.SaveFormat
import com.davils.kide.plugin.terminal.settings.Snippet
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.plugin.terminal.watch.WatchMode
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search
import com.davils.kiro.ui.icons.lucide.Zap
import kotlinx.coroutines.launch

@Composable
internal fun toolMenu(pane: TerminalPane, tools: PaneTools, isShared: Boolean): MenuScope.() -> Unit {
    val scope = rememberCoroutineScope()
    val texts = TerminalTexts.tool
    val find = entryOf(ToolActions.Find, Lucide.Search)
    val mark = entryOf(ToolActions.Mark)
    val link = entryOf(ToolActions.ChooseLink)
    val bookmark = entryOf(ToolActions.Bookmark)
    val rename = entryOf(ToolActions.Rename)
    val lock = entryOf(ToolActions.Lock)
    val share = entryOf(ToolActions.Share)
    val record = entryOf(ToolActions.Record)
    val recordEnd = MenuEntry(label = texts.recordEnd.text(), keys = record.keys, icon = null)
    val isRecorded = pane.session.recorder.isRunning
    val saves = mapOf(
        SaveFormat.Text to entryOf(ToolActions.SaveText),
        SaveFormat.Html to entryOf(ToolActions.SaveHtml),
    )
    val snippets = texts.snippets.text()
    val added = tools.added.map { snippet ->
        Snippet(name = snippet.title.text(), text = snippet.text, isRun = snippet.isStarted)
    }
    val all = tools.snippets + added
    val watching = texts.watch.title.text()
    val modes = mapOf(
        WatchMode.None to texts.watch.none.text(),
        WatchMode.Activity to texts.watch.activity.text(),
        WatchMode.Silence to texts.watch.silence.text(),
    )
    val mode by pane.watch.mode.collectAsState()
    return {
        entry(find) { tools.find() }
        entry(mark) { tools.mark() }
        entry(link) { tools.chooseLink() }
        entry(bookmark) { tools.bookmark() }
        if (all.isNotEmpty()) {
            sub(label = snippets, icon = Lucide.Zap) {
                all.forEach { snippet -> item(label = snippet.name, onClick = { tools.insert(snippet) }) }
            }
        }
        separator()
        entry(rename) { tools.rename() }
        checkbox(label = lock.label, checked = pane.isLocked, onCheckedChange = { tools.lock() }, shortcut = lock.keys)
        checkbox(label = share.label, checked = isShared, onCheckedChange = { tools.share() }, shortcut = share.keys)
        sub(label = watching) {
            modes.forEach { [value, label] ->
                radio(label = label, value = value, selected = mode, onSelect = tools::watch)
            }
        }
        saves.forEach { [format, entry] ->
            entry(entry, isEnabled = tools.isSavable) { scope.launch { tools.save(format) } }
        }
        entry(recordEnd.takeIf { isRecorded } ?: record, isEnabled = isRecorded || tools.isRecordable) {
            scope.launch { tools.record() }
        }
    }
}
