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

package com.davils.kide.plugin.mail.presentation.composer

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.pressIcon
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.MailPage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.flow.first

private const val PLAN: String = "Plan"
private const val DRAFTS: String = "Drafts"
private const val CLOSE: String = "Close"

private suspend fun written(controller: MailController): Composer {
    controller.state.first { found -> found.folder != null }
    controller.write()
    val open = controller.letters.state.first { found -> found.open.size == 1 }
    val composer = open.current.shouldNotBeNull()
    composer.state.first { found -> found.account != null }
    "$open" shouldNotContain composer.id
    return composer
}

@OptIn(ExperimentalTestApi::class)
class LettersTest : FunSpec({
    context("the mails a person writes") {
        test("stand in a bar below the mail, and are stored when they close") {
            val servers = MemoryServers()
            withMail(servers) {
                val controller = controllerOf(state)
                started(controller) {
                    val plan = written(controller)
                    val letters = controller.letters
                    val shown = letters.state
                    plan.subject(PLAN)
                    showing(page = { MailPage(controller) }) {
                        press("New mail")
                        waitUntil { shown.value.open.size == 2 }
                        press(PLAN)
                        shown.value.current shouldBe plan
                        letters.close(plan.id)
                        waitUntil { shown.value.open.size == 1 }
                        await("Write mail")
                        pressIcon(CLOSE)
                        waitUntil { shown.value.open.isEmpty() }
                        shown.value.shown shouldBe null
                        letters.close("gone")
                        letters.askDiscard("gone")
                        letters.discard("gone")
                    }
                }
                servers.count(DRAFTS) shouldBe 1
            }
        }

        test("ask before they are discarded, and take their draft along") {
            val servers = MemoryServers()
            withMail(servers) {
                val controller = controllerOf(state)
                started(controller) {
                    val plan = written(controller)
                    val letters = controller.letters
                    val shown = letters.state
                    plan.text(PLAN)
                    plan.save() shouldBe true
                    servers.count(DRAFTS) shouldBe 1
                    showing(page = { MailPage(controller) }) {
                        press("Discard")
                        press("Cancel")
                        shown.value.open shouldBe listOf(plan)
                        letters.askDiscard(plan.id)
                        await("Discard this mail?")
                        letters.discard(plan.id)
                        waitUntil { shown.value.open.isEmpty() }
                        plan.state.first { found -> found.isErased }
                        press("New mail")
                        press("Discard")
                        waitUntil { shown.value.open.isEmpty() }
                    }
                }
                servers.count(DRAFTS) shouldBe 0
            }
        }

        test("ask before they close when the draft could not be stored") {
            withMail(MemoryServers()) {
                val controller = controllerOf(state)
                started(controller) {
                    val plan = written(controller)
                    val letters = controller.letters
                    val shown = letters.state
                    plan.from(ADA.copy(id = "other"))
                    showing(page = { MailPage(controller) }) {
                        pressIcon(CLOSE)
                        await("Close without saving?")
                        shown.value.isAsking shouldBe true
                        val closing = onAllNodesWithText(CLOSE).onLast()
                        val _ = closing.performClick()
                        waitUntil { shown.value.open.isEmpty() }
                    }
                }
            }
        }
    }
})
