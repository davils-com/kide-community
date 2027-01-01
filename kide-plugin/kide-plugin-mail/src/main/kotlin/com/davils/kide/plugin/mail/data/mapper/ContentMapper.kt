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

import com.davils.kide.plugin.mail.data.dto.mail.ContentRecord
import com.davils.kide.plugin.mail.data.dto.mail.PersonRecord
import com.davils.kide.plugin.mail.domain.model.mail.Attachment
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MessageIds
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.application.core.data.ToDomainMapper
import com.davils.kourier.core.address.MailAddress
import com.davils.kourier.imap.mime.ImapAttachment
import com.davils.kourier.imap.mime.ImapInline
import kotlin.io.encoding.Base64

internal class ContentMapper(
    private val account: String,
    private val person: PersonMapper = PersonMapper(),
) : ToDomainMapper<ContentRecord, MailContent> {
    override fun toDomain(dto: ContentRecord): MailContent {
        val mail = dto.mail
        val place = dto.place
        return MailContent(
            key = MailKey(account = account, folder = place.folder, validity = place.validity, uid = place.uid),
            subject = mail.subject.orEmpty(),
            from = mail.from.firstOrNull()?.let(::personOf),
            to = mail.to.map(::personOf),
            cc = mail.cc.map(::personOf),
            bcc = mail.headers.all("Bcc").flatMap(Person::parse),
            replyTo = mail.replyTo.map(::personOf),
            sentAt = mail.date,
            text = mail.text,
            html = mail.html?.let { html -> embedded(html = html, inlines = mail.inlines) },
            attachments = mail.attachments.mapIndexed(::attachmentOf),
            messageId = mail.messageId?.let(MessageIds::bare),
            inReplyTo = mail.inReplyTo?.let(MessageIds::first),
            references = mail.headers.all("References").flatMap(MessageIds::all),
        )
    }

    private fun personOf(address: MailAddress): Person =
        person.toDomain(PersonRecord(address = address.address, name = address.name))

    private fun attachmentOf(index: Int, attachment: ImapAttachment): Attachment {
        val name = attachment.filename?.let(::cleaned)
        return Attachment(
            name = name?.ifEmpty { null } ?: "attachment-${index + 1}",
            type = attachment.type.value,
            content = attachment.content,
        )
    }

    private fun cleaned(name: String): String {
        val safe = name.replace(regex = UNSAFE, replacement = "_")
        return safe.trim('.', ' ')
    }

    private fun embedded(html: String, inlines: List<ImapInline>): String {
        val images = inlines.filter { inline -> inline.type.value.startsWith("image/") }
        return images.fold(html) { text, inline ->
            val encoded = Base64.encode(inline.content.toByteArray())
            text.replace(
                oldValue = "cid:${MessageIds.bare(inline.contentId)}",
                newValue = "data:${inline.type.value};base64,$encoded",
            )
        }
    }

    private companion object {
        val UNSAFE: Regex = Regex("""[/\\:*?"<>|\p{Cntrl}]""")
    }
}
