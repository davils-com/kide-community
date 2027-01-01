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
import com.davils.kide.plugin.mail.data.dto.mail.ChangeRecord
import com.davils.kide.plugin.mail.data.dto.mail.ContentRecord
import com.davils.kide.plugin.mail.data.dto.mail.DraftRecord
import com.davils.kide.plugin.mail.data.dto.mail.FlagRecord
import com.davils.kide.plugin.mail.data.dto.mail.LetterRecord
import com.davils.kide.plugin.mail.data.dto.mail.ListRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.dto.mail.MarkRecord
import com.davils.kide.plugin.mail.data.dto.mail.PlaceRecord
import com.davils.kide.plugin.mail.data.dto.mail.QueryRecord
import com.davils.kide.plugin.mail.data.dto.mail.SummaryRecord
import com.davils.kide.plugin.mail.data.service.client.MailClients
import com.davils.kide.plugin.mail.data.source.MailboxSource
import com.davils.kiro.application.core.data.Service
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.map
import com.davils.kourier.imap.ImapMailbox
import com.davils.kourier.imap.mailbox.ImapMailboxName
import com.davils.kourier.imap.message.ImapFlag
import com.davils.kourier.imap.message.ImapMessageRef
import com.davils.kourier.imap.message.ImapMessageSet
import com.davils.kourier.imap.message.ImapUid
import com.davils.kourier.imap.message.ImapUidValidity
import com.davils.kourier.imap.outcome.ImapResult
import com.davils.kourier.imap.search.ImapSearchBuilder
import com.davils.kourier.imap.watch.ImapChange
import com.davils.kourier.smtp.message.render
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

internal class ImapMailboxService(private val clients: MailClients) : Service, MailboxSource {
    override suspend fun unread(account: AccountRecord): Outcome<Long, MailFault> {
        val status = mailboxOf(account, ImapMailboxName.INBOX).status()
        return status.toOutcome().map { found -> found.unseen }
    }

    override suspend fun mails(account: AccountRecord, query: QueryRecord): Outcome<ListRecord, MailFault> {
        val mailbox = mailboxOf(account, ImapMailboxName(query.folder))
        return when (val searched = mailbox.search { describe(query) }.toOutcome()) {
            is Outcome.Success -> pageOf(mailbox = mailbox, query = query, found = searched.value)
            is Outcome.Failure -> searched
        }
    }

    override suspend fun mail(account: AccountRecord, place: PlaceRecord): Outcome<ContentRecord, MailFault> {
        val mailbox = mailboxOf(account, ImapMailboxName(place.folder))
        return when (val read = mailbox.message(refOf(place)).toOutcome()) {
            is Outcome.Success -> read.value?.let { mail -> Outcome.Success(ContentRecord(place, mail)) } ?: GONE
            is Outcome.Failure -> read
        }
    }

    override suspend fun mark(account: AccountRecord, places: List<PlaceRecord>, mark: MarkRecord): MailFault? {
        val flags = setOf(FLAGS.getValue(mark.flag))
        return each(account, places) { mailbox, set ->
            when (mark.isSet) {
                true -> mailbox.addFlags(set, flags)
                false -> mailbox.removeFlags(set, flags)
            }
        }
    }

    override suspend fun move(account: AccountRecord, places: List<PlaceRecord>, folder: String): MailFault? =
        each(account, places) { mailbox, set -> mailbox.move(set, ImapMailboxName(folder)) }

    override suspend fun erase(account: AccountRecord, places: List<PlaceRecord>): MailFault? =
        each(account, places) { mailbox, set -> mailbox.delete(set) }

    override suspend fun append(account: AccountRecord, folder: String, letter: LetterRecord): MailFault? {
        val content = letter.mail.render()
        val appended = mailboxOf(account, ImapMailboxName(folder)).append(
            content = content,
            flags = setOf(ImapFlag.SEEN),
        )
        return appended.toOutcome().faultOrNull()
    }

    override suspend fun store(
        account: AccountRecord,
        folder: String,
        draft: DraftRecord,
    ): Outcome<PlaceRecord?, MailFault> {
        val mailbox = mailboxOf(account, ImapMailboxName(folder))
        val appended = mailbox.append(content = draft.content, flags = setOf(ImapFlag.DRAFT, ImapFlag.SEEN))
        return appended.toOutcome().map { stored ->
            val ref = stored.ref ?: refOf(mailbox, draft.messageId)
            ref?.let { found -> placeOf(folder, found) }
        }
    }

    override fun changes(account: AccountRecord): Flow<ChangeRecord> = flow {
        val inbox = clients.of(account).imap.mailbox(ImapMailboxName.INBOX)
        emitAll(inbox.watch().map(::changeOf))
    }

    private suspend fun pageOf(
        mailbox: ImapMailbox,
        query: QueryRecord,
        found: ImapMessageSet,
    ): Outcome<ListRecord, MailFault> {
        val newest = found.uids.sortedDescending()
        val page = newest.drop(query.offset).take(query.limit)
        if (page.isEmpty()) return Outcome.Success(ListRecord(mails = emptyList(), total = newest.size))
        val summaries = mailbox.summaries(ImapMessageSet(found.uidValidity, page))
        return summaries.toOutcome().map { read ->
            val sorted = read.sortedByDescending { summary -> summary.ref.uid }
            ListRecord(mails = sorted.map { summary -> SummaryRecord(query.folder, summary) }, total = newest.size)
        }
    }

    private suspend fun mailboxOf(account: AccountRecord, name: ImapMailboxName): ImapMailbox {
        val client = clients.of(account).imap
        return client.mailbox(name)
    }

    private suspend fun each(
        account: AccountRecord,
        places: List<PlaceRecord>,
        action: suspend (ImapMailbox, ImapMessageSet) -> ImapResult<*>,
    ): MailFault? {
        val groups = places.groupBy { place -> place.folder to place.validity }
        return groups.entries.firstNotNullOfOrNull { (key, found) ->
            val (folder, validity) = key
            val uids = found.map { place -> ImapUid(place.uid) }
            val set = ImapMessageSet(ImapUidValidity(validity), uids)
            val result = action(mailboxOf(account, ImapMailboxName(folder)), set)
            result.toOutcome().faultOrNull()
        }
    }

    private suspend fun refOf(mailbox: ImapMailbox, messageId: String): ImapMessageRef? {
        val found = mailbox.search { header(name = "Message-ID", text = messageId) }
        val refs = found.valueOrNull?.refs.orEmpty()
        return refs.lastOrNull()
    }

    private fun ImapSearchBuilder.describe(query: QueryRecord) {
        if (query.isUnreadOnly) unseen()
        if (query.isFlaggedOnly) flagged()
        if (query.text.isNotBlank()) text(query.text.trim())
    }

    private fun placeOf(folder: String, ref: ImapMessageRef): PlaceRecord =
        PlaceRecord(folder = folder, validity = ref.uidValidity.value, uid = ref.uid.value)

    private fun refOf(place: PlaceRecord): ImapMessageRef =
        ImapMessageRef(uidValidity = ImapUidValidity(place.validity), uid = ImapUid(place.uid))

    private fun changeOf(change: ImapChange): ChangeRecord = when (change) {
        is ImapChange.Arrived -> ChangeRecord(arrived = change.messages.uids.size)
        is ImapChange.Interrupted, is ImapChange.Stopped -> ChangeRecord(isInterrupted = true)
        is ImapChange.Expunged, is ImapChange.FlagsChanged, is ImapChange.Invalidated -> ChangeRecord()
    }

    private companion object {
        val GONE: Outcome<Nothing, MailFault> = Outcome.Failure(MailFault.Gone)
        val FLAGS: Map<FlagRecord, ImapFlag> = mapOf(
            FlagRecord.Seen to ImapFlag.SEEN,
            FlagRecord.Flagged to ImapFlag.FLAGGED,
            FlagRecord.Answered to ImapFlag.ANSWERED,
        )
    }
}
