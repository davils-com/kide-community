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

package com.davils.kide.plugin.mail.fixture

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.service.client.ClientFactory
import com.davils.kourier.core.auth.CredentialsProvider
import com.davils.kourier.imap.ImapClient
import com.davils.kourier.imap.ImapMailbox
import com.davils.kourier.imap.mailbox.ImapMailboxName
import com.davils.kourier.smtp.SmtpClient
import com.davils.kourier.smtp.message.Mail
import com.davils.kourier.smtp.outcome.SmtpSendResult
import com.davils.kourier.testing.imap.InMemoryImapClient
import com.davils.kourier.testing.imap.TestImapMessageBuilder
import com.davils.kourier.testing.imap.testImapMessage
import com.davils.kourier.testing.smtp.RecordingSmtpClient
import com.davils.kourier.testing.smtp.deliveredResultOf
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger

internal class MemoryServers(
    folders: Set<String> = setOf("INBOX", "Sent", "Trash", "Work"),
    private val isTelling: Boolean = true,
    private val others: Map<String, MemoryServers> = emptyMap(),
    result: (Mail) -> SmtpSendResult = ::deliveredResultOf,
) : ClientFactory {
    val reader: InMemoryImapClient = InMemoryImapClient(folders.mapTo(mutableSetOf(), ::ImapMailboxName))
    val sender: RecordingSmtpClient = RecordingSmtpClient(result = result)
    val credentials: ConcurrentLinkedQueue<CredentialsProvider> = ConcurrentLinkedQueue()
    val closed: AtomicInteger = AtomicInteger()
    private val delivered: AtomicInteger = AtomicInteger()

    override fun imap(account: AccountRecord, credentials: CredentialsProvider): ImapClient {
        this.credentials.add(credentials)
        others[account.id]?.let { server -> return server.imap(account, credentials) }
        return object : ImapClient by reader {
            override fun mailbox(name: ImapMailboxName): ImapMailbox {
                val found = reader.mailbox(name)
                return found.takeIf { isTelling } ?: SilentMailbox(found)
            }

            override suspend fun close() {
                val _ = closed.incrementAndGet()
            }
        }
    }

    override fun smtp(account: AccountRecord, credentials: CredentialsProvider): SmtpClient =
        object : SmtpClient by sender {
            override suspend fun close() {
                val _ = closed.incrementAndGet()
            }
        }

    suspend fun deliver(folder: String = "INBOX", block: TestImapMessageBuilder.() -> Unit = {}) {
        val number = delivered.incrementAndGet()
        val message = testImapMessage {
            messageId = "mail-$number@example.com"
            block()
        }
        val _ = reader.mailbox(ImapMailboxName(folder)).append(message)
    }

    suspend fun count(folder: String): Long =
        checkNotNull(reader.mailbox(ImapMailboxName(folder)).status().valueOrNull).messages
}
