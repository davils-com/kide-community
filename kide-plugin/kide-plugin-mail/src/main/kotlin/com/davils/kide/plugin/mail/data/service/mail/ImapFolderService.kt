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

package com.davils.kide.plugin.mail.data.service.mail

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.dto.mail.FolderRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.service.client.MailClients
import com.davils.kide.plugin.mail.data.source.FolderSource
import com.davils.kiro.application.core.data.Service
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.map
import com.davils.kourier.imap.mailbox.ImapMailboxInfo
import com.davils.kourier.imap.mailbox.ImapMailboxName
import com.davils.kourier.imap.message.ImapFlag

internal class ImapFolderService(private val clients: MailClients) : Service, FolderSource {
    override suspend fun folders(account: AccountRecord): Outcome<List<FolderRecord>, MailFault> {
        val client = clients.of(account).imap
        val listed = client.mailboxes().toOutcome()
        return listed.map { found ->
            val open = found.filter(ImapMailboxInfo::isSelectable)
            open.map { info -> counted(account, info) }
        }
    }

    override suspend fun create(account: AccountRecord, folder: String): MailFault? {
        val created = clients.of(account).imap.create(ImapMailboxName(folder))
        return created.toOutcome().faultOrNull()
    }

    override suspend fun rename(account: AccountRecord, folder: String, name: String): MailFault? {
        val renamed = clients.of(account).imap.rename(from = ImapMailboxName(folder), to = ImapMailboxName(name))
        return renamed.toOutcome().faultOrNull()
    }

    override suspend fun delete(account: AccountRecord, folder: String): MailFault? {
        val deleted = clients.of(account).imap.delete(ImapMailboxName(folder))
        return deleted.toOutcome().faultOrNull()
    }

    override suspend fun read(account: AccountRecord, folder: String): MailFault? {
        val mailbox = clients.of(account).imap.mailbox(ImapMailboxName(folder))
        return when (val found = mailbox.search { unseen() }.toOutcome()) {
            is Outcome.Failure -> {
                found.failure
            }

            is Outcome.Success -> {
                val unread = found.value.takeUnless { set -> set.isEmpty } ?: return null
                val marked = mailbox.addFlags(unread, setOf(ImapFlag.SEEN))
                marked.toOutcome().faultOrNull()
            }
        }
    }

    private suspend fun counted(account: AccountRecord, info: ImapMailboxInfo): FolderRecord {
        val mailbox = clients.of(account).imap.mailbox(info.name)
        return FolderRecord(info = info, unread = mailbox.status().valueOrNull?.unseen ?: 0)
    }
}
