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

package com.davils.kide.plugin.terminal.board

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kide.plugin.terminal.board.record.LayoutRecord
import com.davils.kide.plugin.terminal.link.LinkFinder
import com.davils.kide.plugin.terminal.mode.LinkMode
import com.davils.kide.plugin.terminal.mode.MarkMode
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.save.PageWriter
import com.davils.kide.plugin.terminal.save.SaveFormat
import com.davils.kide.plugin.terminal.settings.OptionsStore
import com.davils.kide.plugin.terminal.settings.Snippet
import com.davils.kide.plugin.terminal.watch.WatchMode
import com.davils.kide.sdk.core.terminal.TerminalAddition
import com.davils.kide.sdk.core.terminal.TerminalAdditions
import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.input.TerminalPaste
import com.davils.kiro.platform.terminal.search.TerminalQuery
import com.davils.kiro.ui.transfer.picker.FilePicker
import com.davils.kiro.ui.transfer.picker.SaveRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val ENTER: String = "\r"

private const val RECORDING: String = "cast"

@Stable
internal class PaneTools(
    private val board: TerminalBoard,
    private val store: OptionsStore,
    private val picker: FilePicker,
    private val additions: TerminalAdditions,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val current: BoardTerminal? get() = board.state.value.current
    private val pane: TerminalPane? get() = current?.pane

    val snippets: List<Snippet> get() = store.options.value.snippets
    val added: List<TerminalAddition.Snippet>
        get() = additions.all.value.filterIsInstance<TerminalAddition.Snippet>()

    val isSavable: Boolean get() = store.options.value.isSavable

    var renaming: BoardTerminal? by mutableStateOf(null)
        private set

    var isNaming: Boolean by mutableStateOf(false)
        private set

    val isRecordable: Boolean get() = store.options.value.isRecordable

    fun find() {
        val target = pane ?: return
        target.steer(null)
        val selected = target.selecting.text.orEmpty()
        val last = target.search.query.value
        target.search.look(last ?: TerminalQuery(selected.lineSequence().first()))
    }

    fun turn(steps: Int) {
        val target = pane ?: return
        val range = target.search.turn(steps) ?: return
        target.reveal(range.start.line)
        target.mark()
    }

    fun mark() {
        val target = pane ?: return
        val screen = target.view.screen
        val cursor = screen.cursors.firstOrNull()
        val place = TerminalPlace(
            line = screen.top + (cursor?.row ?: screen.lines.lastIndex),
            column = cursor?.column ?: 0,
        )
        target.steer(MarkMode(target, place))
    }

    fun chooseLink() {
        val target = pane ?: return
        val screen = target.view.screen
        val lines = screen.top..<screen.top + screen.lines.size
        val links = target.session.read { terminal -> LinkFinder.all(terminal, lines, target.options().links) }
        if (links.isEmpty()) return
        val mode = LinkMode(target, links)
        target.steer(mode)
        mode.show()
    }

    fun rename() {
        renaming = current
    }

    fun nameLayout() {
        isNaming = true
    }

    fun namedLayout(name: String?) {
        isNaming = false
        if (!name.isNullOrBlank()) board.keepLayout(name)
    }

    fun removeLayout(layout: LayoutRecord) {
        board.removeLayout(layout.name)
    }

    suspend fun record() {
        val target = pane ?: return
        val recorder = target.session.recorder
        val isOpen = store.options.value.isRecordable
        when (recorder.isRunning) {
            true -> keep(text = recorder.end(), ending = RECORDING)
            false -> if (isOpen) recorder.begin(target.session.read(Terminal::size))
        }
    }

    fun renamed(name: String?) {
        val terminal = renaming ?: return
        renaming = null
        if (name != null) board.rename(terminal.id, name)
    }

    fun lock() {
        val target = pane ?: return
        target.isLocked = !target.isLocked
    }

    fun share() {
        board.share()
    }

    fun watch(mode: WatchMode) {
        val target = pane ?: return
        target.watch.choose(mode)
    }

    fun bookmark() {
        val target = pane ?: return
        target.bookmarks.toggle()
    }

    fun turnBookmark(isBack: Boolean) {
        val target = pane ?: return
        target.bookmarks.turn(isBack)
    }

    fun insert(snippet: Snippet) {
        val target = pane ?: return
        target.paste(TerminalPaste(snippet.text))
        if (snippet.isRun) target.write { _ -> ENTER }
    }

    suspend fun save(format: SaveFormat) {
        val target = pane?.takeIf { isSavable } ?: return
        val text = withContext(dispatcher) {
            when (format) {
                SaveFormat.Text -> PageWriter.textOf(target.session)
                SaveFormat.Html -> PageWriter.pageOf(target.session)
            }
        }
        keep(text = text, ending = format.ending)
    }

    private suspend fun keep(text: String, ending: String) {
        val request = SaveRequest(name = "terminal.$ending", extensions = setOf(ending))
        val _ = picker.save(request, text.encodeToByteArray())
    }
}
