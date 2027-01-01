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

import com.davils.kide.plugin.terminal.fixture.BoardBench
import com.davils.kide.plugin.terminal.fixture.FakeAdditions
import com.davils.kide.plugin.terminal.fixture.FakeProcess
import com.davils.kide.plugin.terminal.fixture.withBoard
import com.davils.kide.plugin.terminal.save.SaveFormat
import com.davils.kide.plugin.terminal.settings.Snippet
import com.davils.kide.plugin.terminal.watch.WatchMode
import com.davils.kide.sdk.core.terminal.TerminalAddition
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val NAME: String = "build"

private val LINES: String = (1..9).joinToString(separator = "\r\n") { number -> "line $number" }

private fun BoardBench.tools(picker: FilePickerMock = FilePickerMock(), vararg added: TerminalAddition): PaneTools =
    PaneTools(board = board, store = store, picker = picker, additions = FakeAdditions(*added))

class PaneToolsTest : FunSpec({
    test("do nothing without a terminal") {
        withBoard {
            val picker = FilePickerMock()
            val tools = tools(picker)
            tools.find()
            tools.turn(1)
            tools.mark()
            tools.chooseLink()
            tools.rename()
            tools.renamed(NAME)
            tools.lock()
            tools.watch(WatchMode.Activity)
            tools.bookmark()
            tools.turnBookmark(isBack = true)
            tools.insert(Snippet(name = "Log", text = "git log"))
            tools.record()
            tools.save(SaveFormat.Text)
            tools.renaming.shouldBeNull()
            picker.saveRequests shouldBe emptyList()
            state.terminals shouldBe emptyMap()
        }
    }

    test("go through the places of the search and the bookmarks") {
        withBoard {
            val process = run(board.open())
            process.say(LINES)
            val current = state.current.shouldNotBeNull()
            val pane = current.pane
            pane.refresh()
            val tools = tools()
            tools.bookmark()
            tools.turn(1)
            tools.find()
            val asked = pane.search.query.value
            asked?.text shouldBe ""
            tools.turnBookmark(isBack = true)
            pane.bookmarks.lines.size shouldBe 1
            tools.chooseLink()
            pane.mode.shouldBeNull()
            tools.watch(WatchMode.Silence)
            pane.watch.mode.value shouldBe WatchMode.Silence
        }
    }

    test("an empty name keeps no arrangement and leaves the terminal its own") {
        withBoard {
            val _ = board.open()
            val tools = tools()
            tools.nameLayout()
            tools.isNaming shouldBe true
            tools.namedLayout(" ")
            tools.isNaming shouldBe false
            state.layouts shouldBe emptyList()
            tools.rename()
            tools.renamed(" ")
            val current = state.current.shouldNotBeNull()
            current.name.shouldBeNull()
        }
    }

    test("type in every terminal that is shown while they share, and in none that is locked") {
        withBoard {
            val first = run(board.open())
            val second = run(board.open(side = DockSide.End))
            val third = run(board.open(side = DockSide.Bottom))
            val locked = state.current.shouldNotBeNull()
            val tools = tools()
            tools.lock()
            tools.share()
            board.show("t2")
            tools.insert(Snippet(name = "List", text = "ls", isRun = true))
            listOf(first, second, third).map(FakeProcess::typed) shouldBe listOf("ls\r", "ls\r", "")
            locked.pane.isLocked shouldBe true
            tools.share()
            tools.insert(Snippet(name = "Folder", text = "pwd"))
            first.typed shouldBe "ls\r"
            second.typed shouldBe "ls\rpwd"
        }
    }

    test("tell with the name of the terminal what came while nobody looked") {
        withBoard {
            val process = run(board.open())
            board.rename(id = "t1", name = NAME)
            board.rename(id = "gone", name = NAME)
            eventually {
                process.say("\u001B]777;notify;Build;ready\u0007")
                notices.single().outside.shouldNotBeNull()
            }
        }
    }

    test("offer the snippets of other plugins") {
        withBoard {
            val snippet = TerminalAddition.Snippet(
                id = "a.log",
                title = Message.of("Log"),
                text = "git log",
                isStarted = false,
            )
            tools(added = arrayOf(snippet)).added shouldBe listOf(snippet)
        }
    }
})
