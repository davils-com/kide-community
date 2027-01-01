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

package com.davils.kide.plugin.terminal.desk

import com.davils.katalog.core.path.Path
import com.davils.kide.plugin.terminal.fixture.BoardBench
import com.davils.kide.plugin.terminal.fixture.WORK
import com.davils.kide.plugin.terminal.fixture.withBoard
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.terminal.OpenedTerminal
import com.davils.kide.sdk.core.terminal.TerminalRequest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val BUILD: String = "gradle build"

private const val CODE: Int = 3

private const val PROMPT: String = "\u001B]133;A\u0007$ \u001B]133;B\u0007"

private val OTHER: Project = Project(name = "Other", root = Path.parse("other://"))

private suspend fun BoardBench.opened(request: TerminalRequest): OpenedTerminal =
    terminals.open(project, request).shouldNotBeNull()

class TerminalDeskTest : FunSpec({
    context("a terminal another plugin opens") {
        test("starts its command and tells how it ended") {
            withBoard {
                val opened = opened(TerminalRequest(name = "Build", command = BUILD, isStarted = true, folder = WORK))
                val process = run("t1")
                state.terminals.getValue("t1").shownName shouldBe "Build"
                process.command.folder shouldBe WORK
                process.say(PROMPT)
                eventually { process.typed shouldBe "$BUILD\r" }
                process.say("\u001B]133;C\u0007\u001B]133;D;$CODE\u0007")
                opened.end() shouldBe CODE
                "$opened" shouldBe "DeskTerminal(t1)"
            }
        }

        test("only shows a command that is not to start") {
            withBoard {
                val opened = opened(TerminalRequest(command = BUILD))
                val process = run("t1")
                process.say(PROMPT)
                eventually { process.typed shouldBe BUILD }
                process.finish(CODE)
                opened.end().shouldBeNull()
            }
        }

        test("tells the end of its shell when there is no command") {
            withBoard {
                val opened = opened(TerminalRequest())
                run("t1").finish(CODE)
                opened.end() shouldBe CODE
            }
        }

        test("can be closed, also before its shell started") {
            withBoard {
                val opened = opened(TerminalRequest())
                opened.close()
                opened.end().shouldBeNull()
                state.terminals shouldBe emptyMap()
            }
        }

        test("needs a project that is open") {
            withBoard { terminals.open(OTHER, TerminalRequest()).shouldBeNull() }
        }
    }

    test("the tool window is shown and closed by turns") {
        withBoard {
            desk.turn()
            shownTools() shouldBe 1
            desk.turn()
            shownTools() shouldBe 0
            "$desk" shouldBe "TerminalDesk"
        }
    }
})
