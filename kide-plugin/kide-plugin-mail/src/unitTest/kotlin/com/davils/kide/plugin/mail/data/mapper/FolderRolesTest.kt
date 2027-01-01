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

package com.davils.kide.plugin.mail.data.mapper

import com.davils.kide.plugin.mail.data.dto.mail.FolderRecord
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kourier.imap.mailbox.ImapMailboxInfo
import com.davils.kourier.imap.mailbox.ImapMailboxName
import com.davils.kourier.imap.mailbox.ImapSpecialUse
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

private const val INBOX: String = "INBOX"

private fun recordOf(name: String, use: ImapSpecialUse? = null): FolderRecord = FolderRecord(
    info = ImapMailboxInfo(
        name = ImapMailboxName(name),
        delimiter = '.',
        specialUse = use,
        isSelectable = true,
        hasChildren = false,
    ),
    unread = 0,
)

private fun rolesOf(vararg records: FolderRecord): Map<String, FolderRole?> {
    val folders = FolderMapper("ada").toFolders(records.toList())
    return folders.associate { folder -> folder.name to folder.role }
}

class FolderRolesTest : FunSpec({
    context("the purpose of a folder without a mark") {
        withData(
            ts = listOf(
                "Sent" to FolderRole.Sent,
                "Gesendet" to FolderRole.Sent,
                "Sent Items" to FolderRole.Sent,
                "Gesendete Elemente" to FolderRole.Sent,
                "INBOX.Sent" to FolderRole.Sent,
                "INBOX.Gesendet" to FolderRole.Sent,
                "Entwürfe" to FolderRole.Drafts,
                "Deleted Items" to FolderRole.Trash,
                "Papierkorb" to FolderRole.Trash,
                "inbox" to FolderRole.Inbox,
                "Work" to null,
                "Work.Sent" to null,
            ),
        ) { (name, role) -> rolesOf(recordOf(name)) shouldBe mapOf(name to role) }
    }

    context("folders that compete for a purpose") {
        test("the mark of the server wins, and each purpose is given once") {
            val roles = rolesOf(
                recordOf(INBOX),
                recordOf("Sent"),
                recordOf(name = "Out", use = ImapSpecialUse.Sent),
                recordOf(name = "All", use = ImapSpecialUse.All),
                recordOf(name = "Star", use = ImapSpecialUse.Flagged),
            )
            roles shouldBe mapOf(
                INBOX to FolderRole.Inbox,
                "Sent" to null,
                "Out" to FolderRole.Sent,
                "All" to FolderRole.Archive,
                "Star" to null,
            )
        }
    }
})
