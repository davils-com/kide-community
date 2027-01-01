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

import com.davils.kide.plugin.mail.data.dto.mail.DraftRecord
import com.davils.kide.plugin.mail.data.dto.mail.LetterRecord
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.newMessageId
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.draft.addressed
import com.davils.kiro.application.core.data.ToDtoMapper
import com.davils.kourier.core.content.ContentType
import com.davils.kourier.smtp.message.MailBuilder
import com.davils.kourier.smtp.message.mail
import com.davils.kourier.smtp.message.renderDraft

internal class DraftMapper(private val account: Account) : ToDtoMapper<Draft, LetterRecord> {
    override fun toDto(model: Draft): LetterRecord {
        val written = mail { describe(model) }
        return LetterRecord(written)
    }

    fun toDraft(model: Draft): DraftRecord {
        val id = account.newMessageId()
        val content = renderDraft { describe(model.addressed().copy(messageId = id)) }
        return DraftRecord(messageId = id, content = content)
    }

    private fun MailBuilder.describe(model: Draft) {
        val sender = account.person
        from(address = sender.address, name = sender.name)
        model.to.forEach { person -> to(address = person.address, name = person.name) }
        model.cc.forEach { person -> cc(address = person.address, name = person.name) }
        model.bcc.forEach { person -> bcc(address = person.address, name = person.name) }
        subject = model.subject.replace(LINES, " ")
        text = model.text
        messageId = model.messageId
        model.replyTo?.let { id -> header(name = "In-Reply-To", value = "<$id>") }
        if (model.references.isNotEmpty()) header(name = "References", value = referencesOf(model.references))
        model.attachments.forEach { file ->
            val type = ContentType(file.type).takeIf { found -> found.isValid } ?: ContentType.OCTET_STREAM
            attach(name = file.name, content = file.content, type = type)
        }
    }

    private fun referencesOf(references: List<String>): String {
        val kept = references.take(1) + references.drop(1).takeLast(KEPT)
        return kept.joinToString(separator = " ") { id -> "<$id>" }
    }

    private companion object {
        const val KEPT: Int = 8
        val LINES: Regex = Regex("""[\r\n]+""")
    }
}
