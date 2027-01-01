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

import com.davils.kide.plugin.terminal.fixture.WORK
import com.davils.kide.plugin.terminal.fixture.withBoard
import com.davils.kide.plugin.terminal.session.SessionStatus
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockSplit
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf

private const val MOST: Int = 64

private const val NAME: String = "build"

private fun folder(path: String): String = "\u001B]7;file://$path\u0007"

class TerminalBoardTest : FunSpec({
    context("opening a terminal") {
        test("puts it beside the others as a tab or a split") {
            withBoard {
                board.open() shouldBe "t1"
                board.open() shouldBe "t2"
                board.open(side = DockSide.End) shouldBe "t3"
                state.layout.groups.map(DockGroup::views) shouldBe listOf(listOf("t1", "t2"), listOf("t3"))
                state.current?.id shouldBe "t3"
                board.show("t1")
                state.current?.id shouldBe "t1"
            }
        }

        test("starts in the folder of the terminal before") {
            withBoard {
                val process = run(board.open())
                process.say(folder(WORK))
                run(board.open()).command.folder shouldBe WORK
                run(board.open(folder = "/gone")).command.folder shouldBe process.command.folder
            }
        }

        test("has an end") {
            withBoard {
                repeat(MOST) { board.open().shouldNotBeNull() }
                board.open().shouldBeNull()
            }
        }
    }

    context("closing a terminal") {
        test("ends its program") {
            withBoard {
                val process = run(board.open())
                val _ = board.open()
                board.close(listOf("t1", "absent"))
                process.isStopped shouldBe true
                state.terminals.keys shouldBe setOf("t2")
                state.layout.views shouldBe listOf("t2")
            }
        }

        test("happens by itself when the shell ends without an error") {
            withBoard {
                val first = run(board.open())
                val second = run(board.open())
                first.finish(0)
                awaitCount(1)
                second.finish(2)
                eventually {
                    val pane = state.terminals.getValue("t2").pane
                    pane.session.state.value.status shouldBe SessionStatus.Ended(2)
                }
                state.terminals.size shouldBe 1
            }
        }
    }

    context("one terminal alone") {
        test("needs another beside it, and ends with a new one") {
            withBoard {
                board.zoom()
                val _ = board.open()
                board.zoom()
                state.zoomed.shouldBeNull()
                val _ = board.open(side = DockSide.Bottom)
                board.zoom()
                state.zoomed shouldBe "t2"
                board.show("t1")
                state.zoomed shouldBe "t1"
                board.close(listOf("t1"))
                state.zoomed.shouldBeNull()
            }
        }
    }

    context("a project without terminals") {
        test("starts with none") {
            withBoard {
                eventually { state.isRead shouldBe true }
                state.terminals shouldBe emptyMap()
                state.current.shouldBeNull()
            }
        }
    }

    test("shows no name of a terminal") {
        withBoard {
            val _ = board.open()
            board.rename(id = "t1", name = NAME)
            state.terminals.getValue("t1").name shouldBe NAME
            "$board ${state.terminals.values}" shouldNotContain NAME
            board.rename(id = "t1", name = " ")
            state.terminals.getValue("t1").name shouldBe null
            board.change { layout -> layout.remove("t1") }
            state.layout.root.shouldBeNull()
        }
    }

    test("splits in both directions") {
        withBoard {
            val _ = board.open()
            val _ = board.open(side = DockSide.End)
            val _ = board.open(side = DockSide.Bottom)
            val split = state.layout.root.shouldBeInstanceOf<DockSplit>()
            split.parts.size shouldBe 2
        }
    }
})
