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

package com.davils.kide.plugin.terminal.window

import androidx.compose.ui.input.key.Key
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.fixture.BASH
import com.davils.kide.plugin.terminal.fixture.FakeProcess
import com.davils.kide.plugin.terminal.fixture.withScreen
import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessProblem
import com.davils.kiro.ui.transfer.content.transferContent
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val WRITING: String = "\u001B]52;c;aGVsbG8=\u0007"

private const val TARGET: String = "https://a.example"

private const val LINES: String = "one\ntwo\u0007"

private const val THREE: Int = 3

private const val FOUR: Int = 4

private const val MANY: Int = 100

private const val STEP: Int = 10

private const val HELLO: String = "hello"

private val TerminalBoard.current: String? get() = state.value.current?.id

class TerminalScreenTest : FunSpec({
    context("the shortcuts") {
        test("open, split, show alone and close") {
            withScreen {
                clickTerminal()
                chord(Key.T)
                awaitProcesses(2)
                chord(Key.D)
                awaitProcesses(THREE)
                chord(Key.D, plain = Key.E, hasShift = true)
                awaitProcesses(FOUR)
                val layout = board.state.value.layout
                layout.groups.size shouldBe THREE
                chord(Key.Enter, hasShift = true)
                await { board.state.value.zoomed != null }
                chord(Key.W)
                await { board.state.value.terminals.size == THREE }
            }
        }

        test("select, copy, paste and empty") {
            withScreen {
                process.say("old\r\nhello")
                awaitText(HELLO)
                clickTerminal()
                chord(Key.A)
                chord(Key.C)
                await { clipboard.content?.text == "old\nhello" }
                chord(Key.K)
                awaitNoText("old")
                clipboard.content = transferContent { text("ls") }
                chord(Key.V)
                await { process.typed == "ls" }
            }
        }
    }

    context("the shortcuts for one terminal") {
        test("go to the next and the previous one") {
            withScreen {
                clickTerminal()
                chord(Key.T)
                await { board.current == "t2" && starter.processes.size == 2 }
                press(
                    mac = listOf(Key.MetaLeft, Key.ShiftLeft, Key.LeftBracket),
                    other = listOf(Key.CtrlLeft, Key.PageUp),
                )
                await { board.current == "t1" }
                clickTerminal()
                press(
                    mac = listOf(Key.MetaLeft, Key.ShiftLeft, Key.RightBracket),
                    other = listOf(Key.CtrlLeft, Key.PageDown),
                )
                await { board.current == "t2" }
            }
        }

        test("show other parts of its history") {
            withScreen {
                process.say((1..MANY).joinToString(separator = "\r\n") { number -> "line $number" })
                awaitText("line $MANY")
                val view = checkNotNull(board.state.value.current).pane.view
                clickTerminal()
                press(listOf(Key.ShiftLeft, Key.MoveHome))
                await { view.screen.top == 0L }
                press(listOf(Key.ShiftLeft, Key.PageDown))
                await { view.screen.top > 0L }
                press(listOf(Key.ShiftLeft, Key.PageUp))
                await { view.screen.top == 0L }
                press(listOf(Key.ShiftLeft, Key.MoveEnd))
                await { view.screen.top == view.screen.bottom }
                process.typed shouldBe ""
            }
        }

        test("change the size of its text") {
            withScreen {
                clickTerminal()
                listOf(Key.Equals, Key.Minus, Key.Zero).forEach { key ->
                    press(mac = listOf(Key.MetaLeft, key), other = listOf(Key.CtrlLeft, key))
                }
                process.typed shouldBe ""
            }
        }
    }

    context("a question") {
        test("comes before a program writes to the clipboard") {
            withScreen {
                process.say(WRITING)
                awaitText("A program in the terminal wants to put this text on the clipboard:")
                click("Cancel")
                awaitNoText("A program in the terminal")
                clipboard.content shouldBe null
                process.say(WRITING)
                click("Allow")
                await { clipboard.content?.text == HELLO }
            }
        }

        test("comes before several lines are pasted and says when they were cleaned") {
            withScreen {
                clipboard.content = transferContent { text(LINES) }
                openMenu()
                click("Paste")
                awaitText("Control characters were removed")
                clipboard.content = transferContent { text("one\ntwo") }
                click("Cancel")
                awaitNoText("Control characters were removed")
                openMenu()
                click("Paste")
                awaitText("Lines: 2. The shell may run each of them at once.")
            }
        }

        test("comes before a program that runs is ended") {
            withScreen {
                process.running = "vim"
                clickTerminal()
                chord(Key.W)
                awaitText("Still running: vim. Closing ends it.")
                click("Close")
                await { process.isStopped }
            }
        }
    }

    context("the menu of a terminal") {
        test("splits it, shows it alone and selects everything") {
            withScreen {
                process.say(HELLO)
                awaitText(HELLO)
                openMenu()
                click("Split right")
                awaitProcesses(2)
                openMenu()
                click("Split down")
                awaitProcesses(THREE)
                openMenu()
                click("Show only this terminal")
                await { board.state.value.zoomed != null }
                openMenu()
                click("Select all")
                openMenu()
                click("Clear")
                starter.processes.none(FakeProcess::isStopped) shouldBe true
            }
        }
    }

    context("a shell that ended") {
        test("says its code and starts again") {
            withScreen {
                process.finish(THREE)
                awaitText("The shell ended with code 3.")
                click("Start again")
                awaitProcesses(2)
                awaitNoText("The shell ended")
            }
        }

        test("says why it does not start") {
            val reasons = mapOf(
                ProcessProblem.NoTerminal to "This system offers no terminal.",
                ProcessProblem.NoProgram to "The shell was not found.",
                ProcessProblem.NoFolder to "The folder does not exist.",
                ProcessProblem.Refused to "The system did not start the shell.",
            )
            withScreen {
                process.finish(1)
                reasons.forEach { [problem, text] ->
                    starter.problem = problem
                    click("Start again")
                    awaitText(text)
                }
            }
        }

        test("leaves the button to open another when it was the last one") {
            withScreen {
                process.finish(0)
                awaitText("No terminal open")
                click("New terminal")
                awaitProcesses(2)
            }
        }
    }

    context("the buttons of the tool window") {
        test("close a terminal by its tab") {
            withScreen {
                val first = process
                closeTab()
                await { first.isStopped }
                awaitText("No terminal open")
            }
        }

        test("open a shell the user chooses") {
            withScreen {
                clickIcon("New terminal with…")
                click("Bash")
                awaitProcesses(2)
                process.command.program shouldBe BASH
            }
        }
    }

    context("a link") {
        test("shows its real target and opens it, unless it is unknown") {
            withScreen {
                process.say("\u001B]8;;$TARGET\u001B\\click here\u001B]8;;\u001B\\")
                awaitText("click here")
                val pane = checkNotNull(board.state.value.current).pane
                pane.point(pane.session.read { terminal -> terminal.linkAt(terminal.all().start) })
                awaitText(TARGET)
                listOf("file:///etc/passwd", "https://broken.example", TARGET).forEach { target ->
                    pane.wish(PaneWish.Open(target))
                }
                await { links.targets.size == 2 }
                links.targets shouldBe listOf("https://broken.example", TARGET)
            }
        }
    }

    context("the text") {
        test("has another size and font at once") {
            withScreen {
                await { process.size != null }
                val before: TerminalSize? = process.size
                clickTerminal()
                aside { store.enlarge(STEP) }
                await { process.size != before }
                process.size shouldNotBe before
            }
        }

        test("waits while a program draws, but not forever") {
            withScreen {
                process.say("\u001B[?2026hhalf")
                awaitText("half")
                process.say("\u001B[?2026l done")
                awaitText("done")
            }
        }
    }
})
