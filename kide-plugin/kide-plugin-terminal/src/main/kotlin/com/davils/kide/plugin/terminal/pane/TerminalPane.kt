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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.input.pointer.PointerIcon
import com.davils.kide.plugin.terminal.look.LookChoice
import com.davils.kide.plugin.terminal.mode.KeyMode
import com.davils.kide.plugin.terminal.picture.PictureBook
import com.davils.kide.plugin.terminal.screen.ScreenColors
import com.davils.kide.plugin.terminal.screen.ScreenMapper
import com.davils.kide.plugin.terminal.search.PaneSearch
import com.davils.kide.plugin.terminal.session.SessionStatus
import com.davils.kide.plugin.terminal.session.TerminalSession
import com.davils.kide.plugin.terminal.watch.PaneWatch
import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.frame.FoundLink
import com.davils.kiro.platform.terminal.frame.TerminalCommand
import com.davils.kiro.platform.terminal.input.InputWriter
import com.davils.kiro.platform.terminal.input.TerminalPaste
import com.davils.kiro.platform.terminal.mode.TerminalModes
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.ui.terminal.input.TerminalInput
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import com.davils.kiro.ui.terminal.view.TerminalViewState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

private val PATIENCE = 150.milliseconds

@Stable
internal class TerminalPane(val session: TerminalSession, val options: () -> PaneOptions) {
    private val wished: Channel<PaneWish> = Channel(Channel.BUFFERED)
    private val sized: Channel<Unit> = Channel(Channel.CONFLATED)
    private val book: PictureBook = PictureBook()
    private var top: Long? = null
    private var start: suspend (folder: String?) -> ProcessCommand? = { null }
    private var first: String? = null

    val view: TerminalViewState = TerminalViewState()
    var look: LookChoice = LookChoice.Kide
        private set

    val selecting: Selecting = Selecting(session)
    val input: TerminalInput = PaneInput(this)
    val commands: CommandHand = CommandHand(this)
    val wishes: Flow<PaneWish> = wished.receiveAsFlow()
    val search: PaneSearch = PaneSearch(session)
    val bookmarks: PaneBookmarks = PaneBookmarks(this)
    val watch: PaneWatch = PaneWatch(session = session, patience = { options().patience })
    val modes: TerminalModes get() = session.read(Terminal::modes)
    val folder: String? get() = session.state.value.folder ?: first

    var colors: ScreenColors? by mutableStateOf(null)
        private set

    var link: FoundLink? by mutableStateOf(null)
        private set

    var mode: KeyMode? by mutableStateOf(null)
        private set

    var isLocked: Boolean by mutableStateOf(false)

    var echo: (text: (TerminalPane) -> String?) -> Unit = {}

    var told: TerminalCommand? by mutableStateOf(null)
        private set

    fun prepare(
        folder: String?,
        look: LookChoice = LookChoice.Kide,
        start: suspend (folder: String?) -> ProcessCommand?,
    ) {
        first = folder
        this.look = look
        this.start = start
    }

    suspend fun run() {
        if (session.state.value.status != SessionStatus.Waiting) return
        sized.receive()
        again()
    }

    suspend fun again() {
        session.start { start(folder) }
    }

    suspend fun follow() {
        session.changes.collect { _ ->
            withFrameNanos { _ -> }
            val isHeld = modes.isSynchronized
            if (isHeld) withTimeoutOrNull(PATIENCE) { session.changes.first { _ -> !modes.isSynchronized } }
            refresh()
        }
    }

    suspend fun seek() {
        val asked = combine(search.query, session.changes) { query, _ -> query }
        val latest = asked.conflate()
        latest.filterNotNull().collect { query ->
            val end = view.screen.top + view.screen.lines.lastIndex
            val isNew = search.find(query, end)
            val found = search.current
            if (isNew && found != null) reveal(found.start.line)
            mark()
            delay(PATIENCE)
        }
    }

    suspend fun draw() {
        book.read(::refresh)
    }

    suspend fun listen() {
        session.events.collect { event ->
            if (event is TerminalEvent.Clipboard) wish(PaneWish.Take(event.text))
        }
    }

    fun paint(palette: TerminalPalette) {
        session.change { terminal -> terminal.palette = palette }
    }

    fun fitted() {
        selecting.take(null)
        val _ = sized.trySend(Unit)
    }

    fun refresh() {
        val frame = session.read { terminal -> terminal.frame(top) }
        if (frame.isAtBottom) top = null
        val shown = ScreenMapper.colorsOf(frame)
        if (shown != colors) colors = shown
        view.screen = ScreenMapper.screenOf(
            frame = frame,
            colors = shown,
            book = book,
            bookmarks = bookmarks.lines,
        )
        mark()
    }

    fun mark() {
        val screen = view.screen
        view.marks = marksOf(range = selecting.range, kind = ScreenMarkKind.Selection, screen = screen) +
            marksOf(range = link?.range, kind = ScreenMarkKind.Link, screen = screen) +
            marksOf(range = search.current, kind = ScreenMarkKind.CurrentMatch, screen = screen) +
            search.ranges.flatMap { range -> marksOf(range = range, kind = ScreenMarkKind.Match, screen = screen) } +
            mode?.marksOn(screen).orEmpty()
    }

    fun point(link: FoundLink?) {
        if (link == this.link) return
        this.link = link
        view.pointer = PointerIcon.Hand.takeIf { link != null } ?: PointerIcon.Text
        mark()
    }

    fun paste(paste: TerminalPaste) {
        write { pane -> InputWriter(pane.modes).paste(paste) }
    }

    fun clear() {
        session.change(Terminal::clear)
        selecting.take(null)
        top = null
        told = null
        refresh()
    }

    fun write(text: (TerminalPane) -> String?) {
        if (isLocked) return
        selecting.take(null)
        told = null
        text(this)?.let(::send)
        echo(text)
        if (top != null) scrollTo(view.screen.bottom)
        mark()
    }

    fun send(text: String) {
        if (isLocked) return
        val _ = session.write(text)
    }

    fun steer(mode: KeyMode?) {
        this.mode?.leave()
        this.mode = mode
        mark()
    }

    fun tell(text: String) {
        view.announcement = text
    }

    fun reveal(line: Long) {
        val screen = view.screen
        val last = screen.top + screen.lines.lastIndex
        if (line < screen.top) scrollTo(line)
        if (line > last) scrollTo(line - screen.lines.lastIndex)
    }

    fun scrollTo(line: Long) {
        val screen = view.screen
        top = line.coerceAtLeast(screen.first).takeIf { found -> found < screen.bottom }
        told = null
        refresh()
    }

    fun show(command: TerminalCommand) {
        scrollTo(command.line)
        told = command
    }

    fun wish(wish: PaneWish) {
        val isAllowed = wish !is PaneWish.Open || options().areLinksOpened
        if (!isAllowed) return
        val _ = wished.trySend(wish)
    }

    override fun toString(): String = "TerminalPane($session)"
}
