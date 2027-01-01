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

import com.davils.kide.plugin.terminal.board.record.AreaRecords
import com.davils.kide.plugin.terminal.board.record.BoardRecord
import com.davils.kide.plugin.terminal.board.record.LayoutRecord
import com.davils.kide.plugin.terminal.board.record.TerminalRecord
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.profile.ProfileChoice
import com.davils.kide.plugin.terminal.profile.Profiles
import com.davils.kide.plugin.terminal.watch.PaneNews
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

private const val MOST_TERMINALS: Int = 64

private const val MOST_LAYOUTS: Int = 32

private val QUIET = 400.milliseconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
internal class TerminalBoard(
    private val project: Project,
    private val folder: String?,
    private val profiles: Profiles,
    private val memory: ProjectState<BoardRecord>,
    private val scope: CoroutineScope,
    private val create: () -> TerminalPane,
    private val tell: (name: String, news: PaneNews) -> Unit,
) {
    private val shared: MutableStateFlow<BoardState> = MutableStateFlow(BoardState())
    private val reading: Job = scope.launch { read() }

    val state: StateFlow<BoardState> = shared.asStateFlow()

    val isBusy: Boolean
        get() {
            val open = shared.value.terminals.values
            return open.any { terminal -> terminal.pane.session.running != null }
        }

    init {
        val _ = scope.launch {
            reading.join()
            val settled = records().debounce(QUIET)
            settled.collect(::write)
        }
    }

    suspend fun open(choice: ProfileChoice? = null, side: DockSide? = null, folder: String? = null): String? {
        reading.join()
        val profile = choice ?: profiles.standard()
        val isFull = shared.value.terminals.size >= MOST_TERMINALS
        if (profile == null || isFull) return null
        val before = shared.value.current
        val near = before?.pane
        val made = terminalOf(profile = profile, folder = folder ?: near?.folder)
        shared.update { state ->
            val target = targetOf(layout = state.layout, beside = before?.id, side = side)
            state.copy(
                terminals = state.terminals + (made.id to made),
                layout = state.layout.move(view = made.id, target = target),
                zoomed = null,
            )
        }
        return made.id
    }

    fun launch(block: suspend CoroutineScope.() -> Unit): Job = scope.launch(block = block)

    fun change(change: (DockLayout) -> DockLayout) {
        shared.update { state -> state.copy(layout = change(state.layout)) }
    }

    fun show(id: String) {
        shared.update { state ->
            state.copy(layout = state.layout.open(id), zoomed = id.takeIf { state.zoomed != null })
        }
    }

    fun zoom() {
        shared.update { state ->
            val isSplit = state.layout.groups.size > 1
            val shown = state.current.takeIf { state.zoomed == null && isSplit }
            state.copy(zoomed = shown?.id)
        }
    }

    fun rename(id: String, name: String?) {
        shared.update { state ->
            val renamed = state.terminals[id]?.named(name)
            state.copy(terminals = state.terminals + listOfNotNull(renamed).associateBy(BoardTerminal::id))
        }
    }

    fun share() {
        shared.update { state -> state.copy(isShared = !state.isShared) }
    }

    fun keepLayout(name: String) {
        shared.update { state ->
            val record = recordOf(state)
            val kept = LayoutRecord(name = name, terminals = record.terminals, areas = record.areas)
            val others = state.layouts.filter { layout -> layout.name != name }
            state.copy(layouts = (others + kept).takeLast(MOST_LAYOUTS))
        }
    }

    fun removeLayout(name: String) {
        shared.update { state -> state.copy(layouts = state.layouts.filter { layout -> layout.name != name }) }
    }

    suspend fun arrange(layout: LayoutRecord) {
        val open = shared.value.terminals
        close(open.keys.toList())
        val next = stateOf(BoardRecord(terminals = layout.terminals, areas = layout.areas))
        shared.update { state -> state.copy(terminals = next.terminals, layout = next.layout, zoomed = null) }
    }

    suspend fun close(ids: List<String>) {
        val closing = ids.mapNotNull { id -> shared.value.terminals[id] }
        shared.update { state ->
            state.copy(
                terminals = state.terminals - ids.toSet(),
                layout = ids.fold(state.layout) { layout, id -> layout.remove(id) },
                zoomed = state.zoomed?.takeUnless { id -> id in ids },
            )
        }
        closing.end()
    }

    suspend fun finish() {
        val last = shared.value
        withContext(NonCancellable) {
            if (last.isRead) write(recordOf(last))
            last.terminals.values.end()
        }
    }

    override fun toString(): String = "TerminalBoard(${shared.value})"

    private suspend fun read() {
        val record = memory.read(project) ?: BoardRecord()
        shared.value = stateOf(record).copy(layouts = record.layouts.distinctBy(LayoutRecord::name).take(MOST_LAYOUTS))
    }

    private suspend fun stateOf(record: BoardRecord): BoardState {
        val choices = profiles.choices()
        val standard = profiles.standard()
        val known = record.terminals.distinctBy(TerminalRecord::id).take(MOST_TERMINALS)
        val terminals = known.mapNotNull { terminal ->
            val profile = choices.firstOrNull { choice -> choice.id == terminal.profile } ?: standard
            profile?.let { found ->
                terminalOf(profile = found, folder = terminal.folder, id = terminal.id, name = terminal.name)
            }
        }
        val byId = terminals.associateBy(BoardTerminal::id)
        return BoardState(
            terminals = byId,
            layout = AreaRecords.layoutOf(areas = record.areas, terminals = byId.keys),
            isRead = true,
        )
    }

    private fun terminalOf(
        profile: ProfileChoice,
        folder: String?,
        id: String = nextId(),
        name: String? = null,
    ): BoardTerminal {
        val pane = create()
        pane.prepare(folder = folder, look = profile.look) { last ->
            profiles.commandOf(profile.id, listOf(last, this.folder))
        }
        pane.echo = { text -> spread(id, text) }
        val follower = scope.launch {
            val _ = launch { pane.watch.run { news -> report(id, news) } }
            follow(id, pane)
        }
        return BoardTerminal(id = id, profile = profile, name = name, pane = pane, follower = follower)
    }

    private fun report(id: String, news: PaneNews) {
        val terminal = shared.value.terminals[id] ?: return
        tell(terminal.shownName, news)
    }

    private fun spread(from: String, text: (TerminalPane) -> String?) {
        val state = shared.value
        if (!state.isShared || state.zoomed != null) return
        val shown = state.layout.groups.mapNotNull { group -> state.terminals[group.active] }
        val others = shown.filter { terminal -> terminal.id != from }
        others.forEach { terminal -> text(terminal.pane)?.let(terminal.pane::send) }
    }

    private suspend fun follow(id: String, pane: TerminalPane) {
        val states = pane.session.state
        val _ = states.filter { state -> state.isCleanEnd }.first()
        val _ = scope.launch { close(listOf(id)) }
    }

    private fun nextId(): String {
        val taken = shared.value.terminals.keys
        val ids = generateSequence(1, Int::inc).map { number -> "t$number" }
        return ids.first { id -> id !in taken }
    }

    private fun targetOf(layout: DockLayout, beside: String?, side: DockSide?): DockTarget {
        val group = beside?.let(layout::groupOf)
        if (group == null || side == null) return DockTarget.Tab(group = group?.id)
        return DockTarget.Beside(group.id, side)
    }

    private fun records() = shared.flatMapLatest { state ->
        val folders = state.terminals.values.map { terminal ->
            terminal.pane.session.state
                .map { session -> session.folder }
                .distinctUntilChanged()
        }
        val moved = combine(folders) { _ -> recordOf(state) }
        moved.takeIf { folders.isNotEmpty() } ?: flowOf(recordOf(state))
    }

    private fun recordOf(state: BoardState): BoardRecord = BoardRecord(
        terminals = state.terminals.values.map { terminal ->
            TerminalRecord(
                id = terminal.id,
                profile = terminal.profile.id,
                name = terminal.name,
                folder = terminal.pane.folder,
            )
        },
        areas = AreaRecords.of(state.layout),
        layouts = state.layouts,
    )

    private suspend fun write(record: BoardRecord) {
        val _ = memory.update(project) { _ -> record }
    }

    private suspend fun Collection<BoardTerminal>.end() {
        coroutineScope { forEach { terminal -> launch { terminal.close() } } }
    }
}
