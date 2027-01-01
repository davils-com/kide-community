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

package com.davils.kide.plugin.mail

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.dto.account.ContactRecord
import com.davils.kide.plugin.mail.data.dto.account.MailSettings
import com.davils.kide.plugin.mail.data.dto.mail.PersonRecord
import com.davils.kide.plugin.mail.data.dto.mail.PlaceRecord
import com.davils.kide.plugin.mail.data.dto.mail.QueryRecord
import com.davils.kide.plugin.mail.data.mapper.AccountMapper
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.Security
import com.davils.kide.plugin.mail.domain.model.account.Server
import com.davils.kide.plugin.mail.domain.model.account.Signature
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.list.MailGroup
import com.davils.kide.plugin.mail.domain.model.list.MailThread
import com.davils.kide.plugin.mail.domain.model.list.Period
import com.davils.kide.plugin.mail.domain.model.mail.Attachment
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailPage
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.usecase.folder.CreateFolderInput
import com.davils.kide.plugin.mail.domain.usecase.folder.RenameFolderInput
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMailsInput
import com.davils.kide.plugin.mail.domain.usecase.mail.MoveMailInput
import com.davils.kide.plugin.mail.presentation.account.AccountState
import com.davils.kide.plugin.mail.presentation.composer.ComposerState
import com.davils.kide.plugin.mail.presentation.folder.FolderTask
import com.davils.kide.plugin.mail.presentation.folder.FoldersState
import com.davils.kide.plugin.mail.presentation.mailbox.MailPick
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.io.bytestring.encodeToByteString
import kotlin.time.Instant

private const val PRIVATE: String = "private"

private val SERVER: Server = Server(host = PRIVATE, port = 993, security = Security.Tls)

private val PERSON: Person = Person(address = "$PRIVATE@example.com", name = PRIVATE)

private val ACCOUNT: Account = Account(
    id = "ada",
    person = PERSON,
    user = PRIVATE,
    incoming = SERVER,
    outgoing = SERVER,
    signature = PRIVATE,
)

private val RECORD: AccountRecord = AccountMapper().toDto(ACCOUNT)

private val KEY: MailKey = MailKey(account = PRIVATE, folder = PRIVATE, validity = 1, uid = 2)

private val FOLDER: Folder = Folder(account = PRIVATE, name = PRIVATE, label = PRIVATE, role = FolderRole.Inbox)

private val SUMMARY: MailSummary = MailSummary(
    key = KEY,
    subject = PRIVATE,
    from = PERSON,
    to = listOf(PERSON),
    sentAt = Instant.fromEpochSeconds(0),
    isRead = false,
    isFlagged = false,
    isAnswered = false,
    hasAttachments = false,
)

private val FILE: Attachment = Attachment(name = PRIVATE, type = PRIVATE, content = PRIVATE.encodeToByteString())

private val DRAFT: Draft =
    Draft(account = PRIVATE, to = listOf(PERSON), subject = PRIVATE, text = PRIVATE, attachments = listOf(FILE))

private val HOLDERS: List<Any> = listOf(
    SERVER,
    PERSON,
    ACCOUNT,
    RECORD,
    RECORD.imap,
    KEY,
    FOLDER,
    FOLDER.copy(role = null),
    SUMMARY,
    FILE,
    DRAFT,
    MailPage(mails = listOf(SUMMARY), total = 1),
    MailSettings(accounts = listOf(RECORD)),
    ContactRecord(address = PRIVATE, name = PRIVATE),
    PersonRecord(address = PRIVATE, name = PRIVATE),
    PlaceRecord(folder = PRIVATE, validity = 1, uid = 2),
    QueryRecord(folder = PRIVATE, text = PRIVATE),
    LoadMailsInput(folder = FOLDER, text = PRIVATE),
    MoveMailInput(keys = listOf(KEY), folder = PRIVATE),
    AccountState(account = ACCOUNT, password = PRIVATE),
    ComposerState(accounts = listOf(ACCOUNT), draft = DRAFT, to = PRIVATE),
    MailPick(keys = setOf(KEY)),
    MailThread(id = PRIVATE, mails = listOf(SUMMARY)),
    MailGroup(period = Period.Today, threads = emptyList()),
    Signature(PRIVATE),
    CreateFolderInput(account = PRIVATE, parent = FOLDER, label = PRIVATE),
    RenameFolderInput(folder = FOLDER, label = PRIVATE),
    FolderTask.Create(account = PRIVATE, parent = FOLDER, label = PRIVATE),
    FolderTask.Rename(FOLDER),
    FoldersState(task = FolderTask.Delete(FOLDER)),
    MailState(accounts = listOf(ACCOUNT), mails = listOf(SUMMARY), query = PRIVATE),
)

class PrivacyTest : FunSpec({
    context("what could reach a log") {
        test("holds no address, no text, no server and no password") {
            HOLDERS.forEach { holder -> "$holder" shouldNotContain PRIVATE }
        }
    }

    context("an account") {
        test("survives being stored") {
            AccountMapper().toDomain(RECORD) shouldBe ACCOUNT
            val other = ACCOUNT.copy(outgoing = SERVER.copy(security = Security.StartTls), isCopying = false)
            AccountMapper().toDomain(AccountMapper().toDto(other)) shouldBe other
        }

        test("is complete only with a valid address, a user and both servers") {
            ACCOUNT.isComplete shouldBe true
            ACCOUNT.copy(user = " ").isComplete shouldBe false
            ACCOUNT.copy(person = Person("nobody")).isComplete shouldBe false
            ACCOUNT.copy(incoming = SERVER.copy(host = "")).isComplete shouldBe false
            ACCOUNT.copy(outgoing = SERVER.copy(port = 0)).isComplete shouldBe false
        }
    }
})
