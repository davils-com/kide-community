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

package com.davils.kide.plugin.mail.data.mock

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.dto.mail.FolderRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.source.FolderSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kore.core.outcome.Outcome
import com.davils.kourier.imap.mailbox.ImapMailboxInfo
import com.davils.kourier.imap.mailbox.ImapMailboxName

internal class FolderMock : Mock, FolderSource {
    private val inbox: ImapMailboxInfo = ImapMailboxInfo(
        name = ImapMailboxName.INBOX,
        delimiter = '/',
        specialUse = null,
        isSelectable = true,
        hasChildren = false,
    )

    override suspend fun folders(account: AccountRecord): Outcome<List<FolderRecord>, MailFault> =
        Outcome.Success(listOf(FolderRecord(info = inbox, unread = 0)))

    override suspend fun create(account: AccountRecord, folder: String): MailFault? = null

    override suspend fun rename(account: AccountRecord, folder: String, name: String): MailFault? = null

    override suspend fun delete(account: AccountRecord, folder: String): MailFault? = null

    override suspend fun read(account: AccountRecord, folder: String): MailFault? = null
}
