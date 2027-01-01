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

import com.davils.kide.plugin.mail.data.dto.mail.PersonRecord
import com.davils.kide.plugin.mail.data.dto.mail.SummaryRecord
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.MessageIds
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.application.core.data.ToDomainMapper
import com.davils.kourier.core.address.MailAddress
import com.davils.kourier.imap.message.ImapFlag

internal class SummaryMapper(
    private val account: String,
    private val person: PersonMapper = PersonMapper(),
) : ToDomainMapper<SummaryRecord, MailSummary> {
    override fun toDomain(dto: SummaryRecord): MailSummary {
        val summary = dto.summary
        val envelope = summary.envelope
        return MailSummary(
            key = MailKey(
                account = account,
                folder = dto.folder,
                validity = summary.ref.uidValidity.value,
                uid = summary.ref.uid.value,
            ),
            subject = envelope.subject.orEmpty(),
            from = envelope.from.firstOrNull()?.let(::personOf),
            to = envelope.to.map(::personOf),
            sentAt = envelope.date ?: summary.internalDate,
            isRead = ImapFlag.SEEN in summary.flags,
            isFlagged = ImapFlag.FLAGGED in summary.flags,
            isAnswered = ImapFlag.ANSWERED in summary.flags,
            hasAttachments = summary.structure.parts.any { part -> part.isAttachment },
            messageId = envelope.messageId?.let(MessageIds::first),
            inReplyTo = envelope.inReplyTo?.let(MessageIds::first),
        )
    }

    private fun personOf(address: MailAddress): Person =
        person.toDomain(PersonRecord(address = address.address, name = address.name))
}
