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

import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.kide.plugin.terminal.board.record.BoardRecord
import com.davils.kide.plugin.terminal.board.record.TerminalRecord
import com.davils.kide.plugin.terminal.fixture.BASH
import com.davils.kide.plugin.terminal.fixture.FakeAdditions
import com.davils.kide.plugin.terminal.fixture.FakeFiles
import com.davils.kide.plugin.terminal.fixture.FakeProcess
import com.davils.kide.plugin.terminal.fixture.FakeStarter
import com.davils.kide.plugin.terminal.fixture.HOME
import com.davils.kide.plugin.terminal.fixture.KeptState
import com.davils.kide.plugin.terminal.fixture.WORK
import com.davils.kide.plugin.terminal.fixture.ZSH
import com.davils.kide.plugin.terminal.fixture.factsOf
import com.davils.kide.plugin.terminal.fixture.sessionOf
import com.davils.kide.plugin.terminal.fixture.usualOptions
import com.davils.kide.plugin.terminal.integration.ShellIntegration
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.profile.ProfileChoice
import com.davils.kide.plugin.terminal.profile.Profiles
import com.davils.kide.plugin.terminal.settings.TerminalOptions
import com.davils.kide.sdk.core.project.Project
import com.davils.kiro.platform.terminal.process.shell.Shell
import com.davils.kiro.platform.terminal.process.shell.ShellEnvironment
import com.davils.kiro.platform.terminal.process.shell.ShellSearch
import com.davils.kiro.platform.terminal.process.shell.ShellSource
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockSide
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

private const val NAME: String = "build"

private const val SECRET: String = "secret"

private val LONGEST = 5.seconds

private val PROJECT = Project(name = "Nori", root = Path.root(Scheme.of("nori")))

private val scope = CoroutineScope(Job())

private fun profiles(): Profiles {
    val files = FakeFiles(programs = setOf(ZSH, BASH), folders = setOf(HOME, WORK))
    return Profiles(
        facts = factsOf(),
        files = files,
        search = ShellSearch(
            sources = listOf(ShellSource { listOf(Shell(ZSH), Shell(BASH)) }),
            files = files,
            scope = scope,
        ),
        environment = ShellEnvironment(facts = factsOf(), name = "Kide", version = "1"),
        integration = ShellIntegration { null },
        options = MutableStateFlow(TerminalOptions()),
        additions = FakeAdditions(),
    )
}

private fun boardOf(memory: KeptState<BoardRecord>, starter: FakeStarter): TerminalBoard = TerminalBoard(
    project = PROJECT,
    folder = HOME,
    profiles = profiles(),
    memory = memory,
    scope = scope,
    create = { TerminalPane(sessionOf(starter), ::usualOptions) },
    tell = { _, _ -> },
)

private fun KeptState<BoardRecord>.records(): List<TerminalRecord> = value?.terminals.orEmpty()

private suspend fun TerminalBoard.run(id: String, starter: FakeStarter): FakeProcess {
    val terminals = state.value.terminals
    val pane = terminals.getValue(id).pane
    pane.fitted()
    pane.run()
    return starter.processes.last()
}

class RestoredBoardTest : FunSpec({
    test("the terminals of a project come back with place, name, shell and folder, never with what they said") {
        val memory = KeptState(BoardRecord())
        val starter = FakeStarter()
        val before = boardOf(memory, starter)
        val first = before.open().shouldNotBeNull()
        val second = before.open(choice = ProfileChoice(id = BASH, name = "Bash"), side = DockSide.Bottom)
        before.rename(id = checkNotNull(second), name = NAME)
        before.run(first, starter).say("$SECRET\u001B]7;file://$WORK\u0007")
        before.finish()
        memory.records().joinToString() shouldNotContain SECRET

        val after = boardOf(memory, starter)
        val state = after.state.first { state -> state.isRead }
        state.layout.groups.map(DockGroup::views) shouldBe listOf(listOf(first), listOf(second))
        state.terminals.getValue(second).name shouldBe NAME
        after.run(first, starter).command.folder shouldBe WORK
        after.run(second, starter).command.program shouldBe BASH
        after.open() shouldBe "t3"
    }

    test("a change is saved soon, also another folder") {
        val memory = KeptState(BoardRecord())
        val starter = FakeStarter()
        val board = boardOf(memory, starter)
        val id = board.open().shouldNotBeNull()
        eventually(LONGEST) { memory.records().map(TerminalRecord::id) shouldBe listOf(id) }
        board.run(id, starter).say("\u001B]7;file://$WORK\u0007")
        eventually(LONGEST) { memory.records().map(TerminalRecord::folder) shouldBe listOf(WORK) }
    }

    test("a terminal whose shell is gone starts with the usual one, and the same terminal is there once") {
        val record = TerminalRecord(id = "t1", profile = "/gone/fish")
        val memory = KeptState(BoardRecord())
        memory.value = BoardRecord(terminals = listOf(record, record))
        val starter = FakeStarter()
        val board = boardOf(memory, starter)
        val read = board.state.first { state -> state.isRead }
        read.terminals.keys shouldBe setOf("t1")
        board.run("t1", starter).command.program shouldBe ZSH
    }

    test("nothing is saved before the file was read") {
        val memory = KeptState(BoardRecord())
        val board = boardOf(memory, FakeStarter())
        board.state.first { state -> state.isRead }.terminals shouldBe emptyMap()
        "$board" shouldBe "TerminalBoard(BoardState(terminals=0, isRead=true))"
    }
})
