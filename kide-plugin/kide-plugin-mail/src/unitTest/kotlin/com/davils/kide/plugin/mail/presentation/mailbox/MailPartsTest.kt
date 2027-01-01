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

import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.isShown
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.folder.FolderList
import com.davils.kide.plugin.mail.presentation.mailbox.list.MailList
import com.davils.kide.plugin.mail.presentation.unread.UnreadPage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private const val UNREAD: Long = 7

private val FOLDERS: List<Folder> = FolderRole.entries.map { role ->
    Folder(account = ADA.id, name = "$role", label = "$role", role = role, unread = UNREAD)
}

private val READ: MailSummary = MailSummary(
    key = MailKey(account = ADA.id, folder = "Inbox", validity = 1, uid = 1),
    subject = "Read",
    from = null,
    to = emptyList(),
    sentAt = Instant.fromEpochSeconds(0),
    isRead = true,
    isFlagged = true,
    isAnswered = false,
    hasAttachments = false,
)

private val FRESH: MailSummary = READ.copy(
    key = READ.key.copy(uid = 2),
    subject = "Fresh",
    from = Person(address = "bob@example.com", name = "Bob"),
    isRead = false,
    isFlagged = false,
)

@OptIn(ExperimentalTestApi::class)
class MailPartsTest : FunSpec({
    context("the parts of the page") {
        test("name each folder and the mails, and offer more") {
            withMail(MemoryServers()) {
                val controller = controllerOf(state)
                val shown = MailState(
                    accounts = listOf(ADA),
                    folders = mapOf(ADA.id to FOLDERS),
                    folder = FOLDERS.first(),
                    mails = listOf(READ, FRESH),
                    total = 3,
                    pick = MailPick.only(READ.key),
                )
                showing(page = { FolderList(shown, controller) }) {
                    listOf("Inbox", "Drafts", "Sent", "Archive", "Junk", "Trash").forEach { name -> await(name) }
                    isShown("$UNREAD") shouldBe true
                }
                showing(page = { MailList(shown, controller) }) {
                    await("Read")
                    await("Bob")
                    press("Load more")
                }
                showing(page = { MailList(shown.copy(isLoading = true), controller) }) { await("Fresh") }
                showing(page = { MailReader(shown.copy(isReading = true), controller) }) {
                    isShown("Choose a mail to read it.") shouldBe false
                }
                showing(page = { MailReader(shown, controller) }) { await("Selected mails: 1") }
                val none = shown.copy(pick = MailPick())
                showing(page = { MailReader(none, controller) }) { await("Choose a mail to read it.") }
            }
        }
    }

    context("the tool window") {
        test("asks for an account while there is none") {
            withMail(servers = MemoryServers(), accounts = emptyList()) {
                showing(page = { UnreadPage(state.find()) }) { await("Add an account to read and write mails.") }
            }
        }
    }
})
