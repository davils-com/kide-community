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

package com.davils.kide.plugin.terminal.session

import com.davils.kide.plugin.terminal.fixture.COMMAND
import com.davils.kide.plugin.terminal.fixture.FakeStarter
import com.davils.kide.plugin.terminal.fixture.WORK
import com.davils.kide.plugin.terminal.fixture.sessionOf
import com.davils.kiro.platform.terminal.ProgressState
import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.ProcessProblem
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

private const val SECRET: String = "secret"

private const val TITLE: String = "\u001B]2;$SECRET\u0007"

private const val WHERE: String = "\u001B[6n"

private const val CODE: Int = 3

private const val PERCENT: Int = 40

private val LONGEST = 5.seconds

private fun folderOf(host: String): String = "\u001B]7;file://$host/srv\u0007"

class TerminalSessionTest : FunSpec({
    context("a session") {
        test("starts its program once and shows what it says") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.running shouldBe null
            session.start { COMMAND }
            session.start { COMMAND }
            val [process] = starter.processes
            session.state.value shouldBe SessionState(status = SessionStatus.Running, folder = WORK)
            process.say("hello")
            session.read { terminal -> terminal.text(terminal.all()) } shouldBe "hello"
            process.running = "vim"
            session.running shouldBe "vim"
        }

        test("says why nothing starts") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.start { null }
            session.state.value.status shouldBe SessionStatus.Failed(ProcessProblem.NoProgram)
            starter.problem = ProcessProblem.NoFolder
            session.start { COMMAND }
            session.state.value.status shouldBe SessionStatus.Failed(ProcessProblem.NoFolder)
            session.state.value.isOver shouldBe true
            session.write("lost") shouldBe false
        }

        test("starts again on an empty screen after its end") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.start { COMMAND }
            starter.processes.single().say("old")
            starter.processes.single().finish(CODE)
            eventually(LONGEST) { session.state.value.status shouldBe SessionStatus.Ended(CODE) }
            session.state.value.isCleanEnd shouldBe false
            session.start { COMMAND }
            starter.processes.size shouldBe 2
            session.read { terminal -> terminal.text(terminal.all()) } shouldBe ""
        }

        test("passes on what is typed and its size, and answers the program") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.start { COMMAND }
            val process = starter.processes.single()
            val size = TerminalSize(columns = 30, rows = 5)
            session.resize(size)
            process.size shouldBe size
            session.write("ls\r") shouldBe true
            process.say(WHERE)
            process.typed shouldBe "ls\r\u001B[1;1R"
        }

        test("ends its program") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.close()
            session.start { COMMAND }
            session.close()
            starter.processes.single().isStopped shouldBe true
        }
    }

    context("what a program tells") {
        test("names the terminal, its folder and its progress") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.start { COMMAND }
            val process = starter.processes.single()
            process.say("$TITLE${folderOf("")}\u001B]9;4;1;$PERCENT\u0007")
            val state = session.state.value
            state.title shouldBe SECRET
            state.folder shouldBe "/srv"
            state.progress shouldBe ProgressState.Running
            state.percent shouldBe PERCENT
            "$state $session" shouldNotContain SECRET
            process.say("\u001B]2; \u0007\u0007")
            session.state.value.title shouldBe null
        }

        test("does not move the folder when it is one of another computer") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.start { COMMAND }
            starter.processes.single().say(folderOf("far.example"))
            session.state.value.folder shouldBe WORK
            starter.processes.single().say(folderOf("ada.local"))
            session.state.value.folder shouldBe "/srv"
        }

        test("waits until somebody listens") {
            val starter = FakeStarter()
            val session = sessionOf(starter)
            session.start { COMMAND }
            starter.processes.single().say("\u001B]52;c;aGk=\u0007")
            val event = session.events.first()
            event.shouldBeInstanceOf<TerminalEvent.Clipboard>().text shouldBe "hi"
        }
    }
})
