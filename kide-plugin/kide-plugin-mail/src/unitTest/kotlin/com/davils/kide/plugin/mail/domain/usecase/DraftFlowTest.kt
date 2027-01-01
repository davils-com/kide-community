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

package com.davils.kide.plugin.mail.domain.usecase

import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.draft.DraftKind
import com.davils.kide.plugin.mail.domain.model.mail.Attachment
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.draft.PrepareDraftInput
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMailsInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.composer.ComposerActions
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldStartWith
import kotlinx.io.bytestring.encodeToByteString

private const val LATER: String = "Hi Bob"
private const val DRAFTS: String = "Drafts"
private const val INBOX: String = "INBOX"
private const val SENT: String = "Sent"

private val LETTER: Draft = Draft(
    account = ADA.id,
    to = listOf(Person(address = "bob@example.com", name = "Bob")),
    bcc = listOf(Person("dan@example.com")),
    subject = "Plan",
    text = "Hi",
    attachments = listOf(Attachment(name = "a.txt", type = "text/plain", content = "x".encodeToByteString())),
    replyTo = "first@example.com",
    references = listOf("first@example.com"),
)

private suspend fun ComposerActions.stored(draft: Draft): MailKey {
    val saved = save(draft) as? Outcome.Success
    return saved.shouldNotBeNull().value.shouldNotBeNull()
}

private suspend fun MailActions.only(folder: String): MailContent {
    val shown = Folder(account = ADA.id, name = folder, label = folder, role = null)
    val page = (mails(LoadMailsInput(shown)) as? Outcome.Success).shouldNotBeNull().value
    val mail = page.mails.single()
    return (read(mail.key) as? Outcome.Success).shouldNotBeNull().value
}

class DraftFlowTest : FunSpec({
    context("a draft on the server") {
        test("is stored in a folder made for it, replaced, and goes on as it was") {
            val servers = MemoryServers()
            withMail(servers) {
                val writing = state.find<ComposerActions>()
                val reading = state.find<MailActions>()
                val first = writing.stored(LETTER)
                val second = writing.stored(LETTER.copy(text = LATER, stored = first))
                servers.count(DRAFTS) shouldBe 1
                val opened = writing.find(reading.drafts.resume(reading.only(DRAFTS))).shouldNotBeNull()
                opened.text.trim() shouldBe LATER
                opened shouldBe LETTER.copy(text = opened.text, stored = second)
            }
        }

        test("needs no recipient, and leaves out an address that is not finished") {
            val servers = MemoryServers()
            withMail(servers) {
                val half = LETTER.copy(to = listOf(Person("bo")), bcc = emptyList())
                val _ = state.find<ComposerActions>().stored(half)
                state.find<MailActions>().only(DRAFTS).to shouldBe emptyList()
            }
        }

        test("is gone once it was sent, and the copy names no hidden recipient") {
            val servers = MemoryServers()
            withMail(servers) {
                val writing = state.find<ComposerActions>()
                val key = writing.stored(LETTER)
                writing.send(LETTER.copy(stored = key)).problem shouldBe null
                servers.count(DRAFTS) shouldBe 0
                state.find<MailActions>().only(SENT).bcc shouldBe emptyList()
            }
        }

        test("of another program keeps its looks") {
            val servers = MemoryServers(setOf(INBOX, DRAFTS))
            servers.deliver(folder = DRAFTS) { html = "<p>Styled</p>" }
            withMail(servers) {
                val reading = state.find<MailActions>()
                val id = reading.drafts.resume(reading.only(DRAFTS))
                val draft = state.find<ComposerActions>().find(id)
                draft.shouldNotBeNull().stored shouldBe null
            }
        }

        test("is found again by its id on a server that does not tell its number") {
            val servers = MemoryServers(isTelling = false)
            withMail(servers) {
                val writing = state.find<ComposerActions>()
                val first = writing.stored(LETTER)
                val second = writing.stored(LETTER.copy(text = LATER, stored = first))
                servers.count(DRAFTS) shouldBe 1
                state.find<MailActions>().only(DRAFTS).key shouldBe second
            }
        }

        test("cannot be stored without its account") {
            withMail(MemoryServers()) {
                val writing = state.find<ComposerActions>()
                writing.save(LETTER.copy(account = "other")) shouldBe Outcome.Failure(Problem.Gone)
            }
        }
    }

    context("the signature") {
        test("stands in a new mail and above the quote of an answer") {
            val servers = MemoryServers()
            servers.deliver { text = "First" }
            withMail(servers = servers, accounts = listOf(ADA.copy(signature = "Ada L."))) {
                val reading = state.find<MailActions>()
                val writing = state.find<ComposerActions>()
                writing.find(reading.drafts.start(ADA.id)).shouldNotBeNull().text shouldBe "\n\nAda L."
                val answer = PrepareDraftInput(mail = reading.only(INBOX), kind = DraftKind.Reply)
                val text = writing.find(reading.drafts.prepare(answer)).shouldNotBeNull().text
                text shouldStartWith "\n\nAda L."
                text.trim() shouldEndWith "> First"
            }
        }
    }

    context("the archive") {
        test("is made on its first use") {
            val servers = MemoryServers()
            servers.deliver()
            withMail(servers) {
                val reading = state.find<MailActions>()
                val key = reading.only(INBOX).key
                reading.archive(listOf(key)) shouldBe null
                servers.count("Archive") shouldBe 1
                reading.archive(emptyList()) shouldBe Problem.Gone
                reading.archive(listOf(key.copy(account = "other"))) shouldBe Problem.Gone
                val folders = (reading.folders(ADA) as? Outcome.Success).shouldNotBeNull().value
                folders.mapNotNull(Folder::role) shouldBe
                    listOf(FolderRole.Inbox, FolderRole.Sent, FolderRole.Archive, FolderRole.Trash)
            }
        }
    }
})
