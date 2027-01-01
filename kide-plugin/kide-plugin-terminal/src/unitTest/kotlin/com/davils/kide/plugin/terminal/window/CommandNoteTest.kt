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

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.plugin.terminal.fixture.withScreen
import com.davils.kide.plugin.terminal.window.composable.CommandNote
import com.davils.kiro.platform.terminal.frame.TerminalCommand
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val PROMPT: String = "\u001B]133;A\u0007$ \u001B]133;B\u0007"

private const val FAILED: Int = 2

private fun startedBy(name: String): String = "\u001B]133;C;cmdline_url=$name\u0007"

private fun endedWith(code: Int): String = "\u001B]133;D;$code\u0007"

private fun commandOf(text: String?, duration: Duration?, code: Int?): TerminalCommand = TerminalCommand(
    number = 1,
    line = 0,
    text = text,
    startedAt = Instant.DISTANT_PAST,
    duration = duration,
    exitCode = code,
)

@OptIn(ExperimentalTestApi::class)
private fun shows(command: TerminalCommand, text: String) {
    runComposeUiTest {
        setContent { CommandNote(command = command, modifier = Modifier) }
        val _ = onNodeWithText(text).assertExists()
    }
}

class CommandNoteTest : FunSpec({
    context("the note about a command") {
        test("says how it ended and how long it took") {
            shows(commandOf(text = "make", duration = 2_340.milliseconds, code = 0), text = "make · Done after 2.3 s")
            shows(commandOf(text = null, duration = 75.seconds, code = null), text = "Done after 01:15")
            val long = commandOf(text = "a\nb", duration = 1.hours, code = FAILED)
            shows(long, text = "a · Ended with code 2 after 01:00:00")
            shows(commandOf(text = "top", duration = null, code = null), text = "top · Still running")
        }

        test("comes with the way to a command and goes with the next key") {
            withScreen {
                val first = "${PROMPT}make\r\n${startedBy("make")}broken\r\n${endedWith(FAILED)}"
                process.say("$first${PROMPT}ls\r\n${startedBy("ls")}a\r\n${endedWith(0)}$PROMPT")
                awaitText("broken")
                clickTerminal()
                chord(Key.DirectionUp)
                awaitText("ls · Done after")
                chord(Key.DirectionUp)
                awaitText("make · Ended with code 2 after")
                chord(Key.A, plain = Key.O, hasShift = true)
                val selecting = checkNotNull(board.state.value.current).pane.selecting
                await { selecting.text?.trim() == "broken" }
                repeat(2) { chord(Key.DirectionDown) }
                awaitNoText("Done after")
                process.typed shouldBe ""
            }
        }
    }
})
