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
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.domain.model.mail.MailMark
import com.davils.kide.plugin.mail.domain.model.mail.MailPage
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.draft.PrepareDraftInput
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMailsInput
import com.davils.kide.plugin.mail.domain.usecase.mail.MarkMailInput
import com.davils.kide.plugin.mail.domain.usecase.mail.MoveMailInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.composer.ComposerActions
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kore.core.outcome.Outcome
import com.davils.kourier.core.content.ContentType
import com.davils.kourier.smtp.outcome.SmtpFailure
import com.davils.kourier.smtp.outcome.SmtpSendResult
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.io.bytestring.encodeToByteString

private const val MANY: Int = 60
private const val TRASH: String = "Trash"
private const val SENT: String = "Sent"
private const val BOB: String = "bob@example.com"
private const val FILE: String = "a.txt"

private val INBOX: Folder = Folder(account = ADA.id, name = "INBOX", label = "Inbox", role = FolderRole.Inbox)

private val TO_BOB: Draft = Draft(
    account = ADA.id,
    to = listOf(Person(BOB)),
    subject = "Plan",
    text = "Hi",
)

private suspend fun MailActions.page(input: LoadMailsInput = LoadMailsInput(INBOX)): MailPage =
    (mails(input) as? Outcome.Success).shouldNotBeNull().value

private suspend fun MailActions.first(input: LoadMailsInput = LoadMailsInput(INBOX)): MailSummary =
    page(input).mails.first()

private suspend fun MailActions.newest(): MailContent {
    val key = first().key
    return (read(key) as? Outcome.Success).shouldNotBeNull().value
}

private suspend fun ComposerActions.draft(id: String): Draft = find(id).shouldNotBeNull()

class MailFlowTest : FunSpec({
    context("reading") {
        test("lists the folders with the inbox first and knows their purpose") {
            withMail(MemoryServers()) {
                val loaded = state.find<MailActions>().folders(ADA)
                val folders = (loaded as? Outcome.Success).shouldNotBeNull().value
                folders.map(Folder::role) shouldBe listOf(FolderRole.Inbox, FolderRole.Sent, FolderRole.Trash, null)
            }
        }

        test("lists the newest mail first, in pages, and finds by text and by what is unread") {
            val servers = MemoryServers()
            repeat(MANY) { index -> servers.deliver { subject = "Mail $index" } }
            withMail(servers) {
                val actions = state.find<MailActions>()
                val first = actions.page()
                first.total shouldBe MANY
                first.mails.first().subject shouldBe "Mail ${MANY - 1}"
                val second = actions.page(LoadMailsInput(folder = INBOX, loaded = mapOf(ADA.id to first.mails.size)))
                (first.mails + second.mails).distinctBy { mail -> mail.key }.size shouldBe MANY
                actions.page(LoadMailsInput(folder = INBOX, text = "Mail 42")).total shouldBe 1
                val key = first.mails.first().key
                actions.mark(MarkMailInput(keys = listOf(key), mark = MailMark.Read, isSet = true)) shouldBe null
                actions.page(LoadMailsInput(folder = INBOX, filter = MailFilter.Unread)).total shouldBe MANY - 1
                actions.mark(MarkMailInput(keys = listOf(key), mark = MailMark.Read, isSet = false)) shouldBe null
                actions.page(LoadMailsInput(folder = INBOX, filter = MailFilter.Unread)).total shouldBe MANY
            }
        }

        test("opens a mail with its attachments, whose names cannot leave a directory") {
            val servers = MemoryServers()
            servers.deliver {
                subject = "Files"
                html = "<p>Hello</p>"
                attach(filename = "../../evil.sh", content = "x".encodeToByteString(), type = ContentType.OCTET_STREAM)
            }
            withMail(servers) {
                val content = state.find<MailActions>().newest()
                content.html.shouldNotBeNull() shouldContain "Hello"
                val [attachment] = content.attachments
                attachment.name shouldNotContain "/"
                attachment.content shouldBe "x".encodeToByteString()
            }
        }

        test("moves and deletes a mail, and says when it is gone") {
            val servers = MemoryServers()
            servers.deliver()
            withMail(servers) {
                val actions = state.find<MailActions>()
                val key = actions.first().key
                actions.move(MoveMailInput(keys = listOf(key), folder = TRASH)) shouldBe null
                servers.count(INBOX.name) shouldBe 0
                actions.read(key) shouldBe Outcome.Failure(Problem.Gone)
                val trash = INBOX.copy(name = TRASH, role = FolderRole.Trash)
                actions.erase(listOf(actions.first(LoadMailsInput(trash)).key)) shouldBe null
                servers.count(TRASH) shouldBe 0
            }
        }

        test("says for an account that is gone that it is") {
            withMail(servers = MemoryServers(), accounts = emptyList()) {
                state.find<MailActions>().mails(LoadMailsInput(INBOX)) shouldBe Outcome.Failure(Problem.Gone)
            }
        }
    }

    context("writing") {
        test("sends a mail and keeps the same mail in Sent") {
            val servers = MemoryServers()
            withMail(servers) {
                val file = Attachment(name = FILE, type = "text/plain", content = "x".encodeToByteString())
                val delivery = state.find<ComposerActions>().send(TO_BOB.copy(attachments = listOf(file)))
                delivery.isSent shouldBe true
                delivery.problem shouldBe null
                val [sent] = servers.sender.mails.value
                sent.subject shouldBe TO_BOB.subject
                val actions = state.find<MailActions>()
                val folder = INBOX.copy(name = SENT, role = FolderRole.Sent)
                val copy = actions.page(LoadMailsInput(folder)).mails.first()
                copy.isRead shouldBe true
                val content = (actions.read(copy.key) as? Outcome.Success).shouldNotBeNull().value
                content.messageId shouldBe sent.messageId
                content.attachments.map(Attachment::name) shouldBe listOf(FILE)
            }
        }

        test("keeps no copy where the server does it, and makes the folder where it is missing") {
            val silent = MemoryServers()
            withMail(servers = silent, accounts = listOf(ADA.copy(isCopying = false))) {
                state.find<ComposerActions>().send(TO_BOB).problem shouldBe null
                silent.count(SENT) shouldBe 0
            }
            val bare = MemoryServers(setOf(INBOX.name))
            withMail(bare) {
                state.find<ComposerActions>().send(TO_BOB).problem shouldBe null
                bare.count(SENT) shouldBe 1
            }
        }

        test("sends nothing without a valid recipient") {
            val servers = MemoryServers()
            withMail(servers) {
                val actions = state.find<ComposerActions>()
                actions.send(TO_BOB.copy(to = emptyList())).problem shouldBe Problem.NoRecipient
                actions.send(TO_BOB.copy(cc = listOf(Person("nobody")))).problem shouldBe Problem.InvalidAddress
                actions.send(TO_BOB.copy(account = "other")).problem shouldBe Problem.Gone
                servers.sender.mails.value shouldBe emptyList()
            }
        }

        test("neither sends again nor keeps a copy when it is open whether the mail left") {
            val servers = MemoryServers(
                result = { SmtpSendResult.Failed(failure = SmtpFailure.Ambiguous("lost"), attempts = 1) },
            )
            withMail(servers) {
                val delivery = state.find<ComposerActions>().send(TO_BOB)
                delivery.isSent shouldBe false
                delivery.problem shouldBe Problem.Ambiguous
                servers.sender.mails.value.size shouldBe 1
                servers.count(SENT) shouldBe 0
            }
        }

        test("answers in the thread, to everyone but oneself, and marks the mail as answered") {
            val servers = MemoryServers()
            servers.deliver {
                from = BOB
                to = listOf("ada@example.com", "eve@example.com")
                subject = "Plan"
                text = "First\nSecond"
            }
            withMail(servers) {
                val actions = state.find<MailActions>()
                val mail = actions.newest()
                val id = actions.drafts.prepare(PrepareDraftInput(mail = mail, kind = DraftKind.ReplyAll))
                val draft = state.find<ComposerActions>().draft(id)
                draft.subject shouldBe "Re: Plan"
                draft.to.map(Person::address) shouldBe listOf(BOB)
                draft.cc.map(Person::address) shouldBe listOf("eve@example.com")
                draft.text shouldContain "> First\n> Second"
                draft.references shouldContain mail.messageId
                state.find<ComposerActions>().send(draft).isSent shouldBe true
                actions.first().isAnswered shouldBe true
                val again = actions.drafts.prepare(PrepareDraftInput(mail.copy(subject = "RE: Plan"), DraftKind.Reply))
                state.find<ComposerActions>().draft(again).subject shouldBe "RE: Plan"
            }
        }

        test("forwards the text and the files") {
            val servers = MemoryServers()
            servers.deliver { attach(filename = FILE, content = "x".encodeToByteString()) }
            withMail(servers) {
                val actions = state.find<MailActions>()
                val id = actions.drafts.prepare(PrepareDraftInput(mail = actions.newest(), kind = DraftKind.Forward))
                val draft = state.find<ComposerActions>().draft(id)
                draft.to shouldBe emptyList()
                draft.attachments.map(Attachment::name) shouldBe listOf(FILE)
                state.find<ComposerActions>().discard(id)
                state.find<ComposerActions>().find(id) shouldBe null
            }
        }
    }
})
