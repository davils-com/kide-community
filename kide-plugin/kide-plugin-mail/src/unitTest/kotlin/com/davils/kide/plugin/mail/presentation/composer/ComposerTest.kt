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

import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryFile
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.composing
import com.davils.kide.plugin.mail.fixture.withMail
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.milliseconds

private const val DRAFTS: String = "Drafts"

class ComposerTest : FunSpec({
    context("the page for writing") {
        test("sends what the person wrote once, and then lets the tab go") {
            val servers = MemoryServers()
            withMail(servers) {
                composing(state) { composer ->
                    composer.state.first { found -> found.account?.id == ADA.id }.isUnsaved shouldBe false
                    composer.to("Bob <bob@example.com>")
                    composer.cc("eve@example.com")
                    composer.bcc("dan@example.com")
                    composer.subject("Plan")
                    composer.text("Hi")
                    composer.attach(listOf(MemoryFile("a.txt", "x".encodeToByteArray()))) shouldBe true
                    composer.state.first { found -> found.draft.attachments.size == 1 }.isUnsaved shouldBe true
                    composer.send()
                    composer.send()
                    composer.state.first { found -> found.isSent }.isUnsaved shouldBe false
                    val mails = servers.sender.mails
                    val [mail] = mails.value
                    mail.subject shouldBe "Plan"
                    val attachment = mail.attachments.single()
                    attachment.type.value shouldBe "text/plain"
                    composer.text("Late")
                    composer.state.value.draft.text shouldBe "Hi"
                    composer.attach(listOf(MemoryFile("b.txt", ByteArray(1)))) shouldBe false
                }
            }
        }

        test("keeps the text when sending fails, and refuses a file that is too large") {
            withMail(MemoryServers()) {
                composing(state) { composer ->
                    composer.state.first { found -> found.account != null }
                    composer.text("Hi")
                    composer.send()
                    val failed = composer.state.first { found -> found.problem != null }
                    failed.problem shouldBe Problem.NoRecipient
                    failed.isUnsaved shouldBe true
                    composer.attach(listOf(MemoryFile("big.bin", null)))
                    composer.state.first { found -> found.problem == Problem.TooLarge }
                    composer.attach(listOf(MemoryFile("small.unknown", ByteArray(1))))
                    val attached = composer.state.first { found -> found.draft.attachments.isNotEmpty() }
                    composer.detach(attached.draft.attachments.single())
                    composer.from(ADA)
                    composer.state.value.draft.attachments shouldBe emptyList()
                }
            }
        }

        test("stores the draft after a pause, replaces it, and erases it") {
            val servers = MemoryServers()
            withMail(servers) {
                composing(desk = state, pause = 10.milliseconds) { composer ->
                    composer.state.first { found -> found.account != null }
                    composer.erase()
                    servers.count("Work") shouldBe 0
                }
                composing(desk = state, pause = 10.milliseconds) { composer ->
                    composer.state.first { found -> found.account != null }
                    composer.save() shouldBe true
                    composer.to("half an addr")
                    composer.text("One")
                    val first = composer.state.first { found -> found.draft.stored != null && !found.isUnsaved }
                    composer.text("Two")
                    val second = composer.state.first { found ->
                        found.draft.stored != first.draft.stored && !found.isUnsaved
                    }
                    second.problem shouldBe null
                    servers.count(DRAFTS) shouldBe 1
                    composer.erase()
                    servers.count(DRAFTS) shouldBe 0
                    composer.text("Late")
                    composer.state.value.draft.text shouldBe "Two"
                }
            }
        }

        test("says when the draft could not be stored, and swaps the signature with the sender") {
            withMail(MemoryServers()) {
                composing(state) { composer ->
                    composer.state.first { found -> found.account != null }
                    val eve = ADA.copy(id = "eve", signature = "Eve")
                    composer.from(eve)
                    composer.state.value.draft.text shouldBe eve.sign.block
                    composer.save() shouldBe false
                    composer.state.value.problem shouldBe Problem.Gone
                    composer.state.value.isUnsaved shouldBe true
                }
            }
        }
    }
})
