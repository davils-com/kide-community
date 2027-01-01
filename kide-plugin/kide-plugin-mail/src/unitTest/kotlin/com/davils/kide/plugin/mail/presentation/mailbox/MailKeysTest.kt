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

package com.davils.kide.plugin.mail.presentation.mailbox

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.type
import com.davils.kide.plugin.mail.fixture.withMail
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val HELLO: String = "Hello"
private const val SOME: Int = 4
private const val LETTERS: Int = 4
private val CTRL: List<Key> = listOf(Key.CtrlLeft)

@OptIn(ExperimentalTestApi::class)
class MailKeysTest : FunSpec({
    context("the keys") {
        test("walk through the list and act on the picked mails") {
            val servers = MemoryServers()
            repeat(SOME) { index -> servers.deliver { subject = "Mail $index" } }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }) {
                        press("Mail 3")
                        type(Key.DirectionDown)
                        waitUntil { states.value.content?.subject == "Mail 2" }
                        type(Key.DirectionUp)
                        waitUntil { states.value.summary?.isRead == true }
                        type(Key.U)
                        waitUntil { states.value.summary?.isRead == false }
                        type(Key.Q)
                        waitUntil { states.value.summary?.isRead == true }
                        type(Key.U, CTRL)
                        waitUntil { states.value.summary?.isRead == false }
                        type(Key.Insert)
                        waitUntil { states.value.summary?.isFlagged == true }
                        type(Key.Enter)
                        type(Key.Delete)
                        waitUntil { states.value.mails.size == SOME - 1 }
                        type(Key.Backspace)
                        waitUntil { states.value.mails.size == SOME - 2 }
                        type(Key.A, CTRL)
                        states.value.pick.keys.size shouldBe SOME - 2
                    }
                }
                servers.count("Trash") shouldBe 1
                servers.count("Archive") shouldBe 1
            }
        }

        test("write, answer and send, and leave a letter alone while it is typed") {
            val servers = MemoryServers()
            servers.deliver { subject = HELLO }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }) {
                        press(HELLO)
                        waitUntil { states.value.content != null }
                        val letters = controller.letters
                        listOf(
                            Key.R to CTRL,
                            Key.R to CTRL + Key.ShiftLeft,
                            Key.F to CTRL,
                            Key.N to CTRL,
                        ).forEachIndexed { index, (key, held) ->
                            press("Inbox")
                            press(HELLO)
                            waitUntil { states.value.content != null }
                            type(key, held)
                            waitUntil { letters.state.value.open.size == index + 1 }
                        }
                        letters.state.value.open.size shouldBe LETTERS
                        val composer = letters.current.shouldNotBeNull()
                        waitUntil { composer.state.value.account != null }
                        composer.to("bob@example.com")
                        press("Write mail")
                        type(Key.Enter, CTRL)
                        val sent = servers.sender.mails
                        waitUntil { sent.value.size == 1 }
                    }
                }
            }
        }
    }
})
