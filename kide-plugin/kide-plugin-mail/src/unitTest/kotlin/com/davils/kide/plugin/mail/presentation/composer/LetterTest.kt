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

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryFile
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.composing
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import java.util.concurrent.atomic.AtomicInteger

@OptIn(ExperimentalTestApi::class)
class LetterTest : FunSpec({
    context("the page for writing") {
        test("attaches a file, lets it go, and sends") {
            val servers = MemoryServers()
            val discarded = AtomicInteger()
            val picker = FilePickerMock(files = listOf(MemoryFile("a.txt", ByteArray(1))))
            withMail(servers) {
                composing(state) { composer ->
                    composer.state.first { found -> found.account != null }
                    val page = @Composable { Letter(composer) { val _ = discarded.incrementAndGet() } }
                    showing(page = page, picker = picker) {
                        press("Attach files")
                        await("a.txt (1 KB)")
                        val attached = composer.state.value.draft
                        composer.detach(attached.attachments.single())
                        composer.state.first { found -> found.draft.attachments.isEmpty() }
                        composer.to("bob@example.com")
                        press("Cc/Bcc")
                        await("Bcc")
                        press("Discard")
                        discarded.get() shouldBe 1
                        press("Send")
                        await("The mail was sent. You can close this tab.")
                    }
                }
                servers.sender.mails.value.size shouldBe 1
            }
        }

        test("offers the sender among several accounts, and keeps the copies in sight") {
            val eve = ADA.copy(id = "eve", person = Person("eve@example.com"))
            withMail(servers = MemoryServers(), accounts = listOf(ADA, eve)) {
                composing(state) { composer ->
                    composer.state.first { found -> found.accounts.size == 2 }
                    composer.cc("bob@example.com")
                    showing(page = { Letter(composer, onDiscard = { }) }) {
                        await("Bcc")
                        press(ADA.label)
                        press(eve.label)
                        waitUntil { composer.state.value.account == eve }
                        composer.save() shouldBe true
                        await("Saved in Drafts")
                    }
                }
            }
        }
    }
})
