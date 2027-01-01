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

import com.davils.kide.plugin.terminal.fixture.PaneBench
import com.davils.kide.plugin.terminal.fixture.paneOf
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PROMPT: String = "\u001B]133;A\u0007$ \u001B]133;B\u0007"

private const val STARTED: String = "\r\n\u001B]133;C\u0007"

private const val ENDED: String = "\u001B]133;D;0\u0007"

private const val LEFT: String = "\u001B[D"

private const val RIGHT: String = "\u001B[C"

private const val WORD: String = "hello"

private const val SECOND: Long = 6

private const val INSIDE: Int = 4

private val LONG: String = List(size = 5) { line -> "line $line\r\n" }.joinToString(separator = "")

private val TWO: String = "${PROMPT}one$STARTED$LONG$ENDED${PROMPT}two$STARTED$LONG$ENDED$PROMPT"

private fun PaneBench.click(column: Int, line: Long = 0) {
    pane.commands.moveTo(TerminalPlace(line = line, column = column))
}

class CommandHandTest : FunSpec({
    context("the commands of a terminal") {
        test("are gone through one by one") {
            val bench = paneOf(TWO)
            val commands = bench.pane.commands
            commands.turn(isBack = true)
            bench.pane.view.screen.top shouldBe SECOND
            commands.turn(isBack = true)
            bench.pane.view.screen.top shouldBe 0
            commands.turn(isBack = true)
            bench.pane.view.screen.top shouldBe 0
            commands.turn(isBack = false)
            bench.pane.view.screen.top shouldBe SECOND
            repeat(2) { commands.turn(isBack = false) }
            bench.pane.view.screen.top shouldBe bench.pane.view.screen.bottom
        }

        test("give the output of the last one that wrote something") {
            val bench = paneOf("${PROMPT}one$STARTED$WORD\r\n$ENDED$PROMPT")
            bench.pane.commands.selectOutput()
            bench.selected?.trim() shouldBe WORD
        }

        test("have no output before the first one") {
            val bench = paneOf(WORD)
            bench.pane.commands.selectOutput()
            bench.selected shouldBe null
        }
    }

    context("a click") {
        test("moves the cursor within the text that is typed") {
            val bench = paneOf("$PROMPT$WORD")
            bench.click(column = INSIDE)
            bench.process.typed shouldBe LEFT.repeat(n = 3)
            val back = paneOf("$PROMPT$WORD${LEFT.repeat(WORD.length)}")
            back.click(column = INSIDE)
            back.process.typed shouldBe RIGHT.repeat(n = 2)
        }

        test("on the prompt goes to the begin of the text") {
            val bench = paneOf("$PROMPT$WORD")
            bench.click(column = 0)
            bench.process.typed shouldBe LEFT.repeat(WORD.length)
        }

        test("works in a shell that does not tell where the text begins") {
            val bench = paneOf("\u001B]133;A\u0007$ $WORD")
            bench.click(column = INSIDE)
            bench.process.typed shouldBe LEFT.repeat(n = 3)
        }

        test("counts a wide sign as one step") {
            val bench = paneOf("${PROMPT}漢字")
            bench.click(column = INSIDE)
            bench.process.typed shouldBe LEFT
        }

        test("moves nothing when the text goes on in another line") {
            val bench = paneOf("$PROMPT$WORD\r\n> more")
            bench.click(column = INSIDE)
            bench.process.typed shouldBe ""
        }

        test("moves nothing elsewhere, while a program runs and without the integration") {
            val above = paneOf("text\r\n$PROMPT$WORD")
            above.click(column = 1)
            above.process.typed shouldBe ""
            val running = paneOf("${PROMPT}one$STARTED$WORD")
            running.click(column = 1, line = 1)
            running.process.typed shouldBe ""
            val plain = paneOf(WORD)
            plain.click(column = 1)
            plain.process.typed shouldBe ""
        }
    }
})
