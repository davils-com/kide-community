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

package com.davils.kide.plugin.mail.domain.usecase.draft

import com.davils.kide.plugin.mail.data.repository.AccountRepository
import com.davils.kide.plugin.mail.data.repository.OutboxRepository
import com.davils.kide.plugin.mail.data.repository.PreferenceRepository
import com.davils.kide.plugin.mail.domain.model.account.Preferences
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.draft.DraftKind
import com.davils.kide.plugin.mail.domain.model.list.MailCalendar
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.application.core.domain.UseCase

internal class PrepareDraft(
    private val accounts: AccountRepository,
    private val outbox: OutboxRepository,
    private val preferences: PreferenceRepository,
) : UseCase<PrepareDraftInput, String> {
    private val wishes: Preferences get() = preferences.preferences.current()

    override suspend fun invoke(input: PrepareDraftInput): String {
        val mail = input.mail
        val draft = when (input.kind) {
            DraftKind.Reply -> reply(mail)
            DraftKind.ReplyAll -> reply(mail).copy(cc = othersOf(mail))
            DraftKind.Forward -> forward(mail)
        }
        return outbox.keep(draft)
    }

    private fun reply(mail: MailContent): Draft = Draft(
        account = mail.key.account,
        to = answeredOf(mail),
        subject = subjectOf(prefix = REPLY, subject = mail.subject),
        text = signOf(mail) + quoteOf(mail),
        answered = mail.key,
        replyTo = mail.messageId,
        references = mail.references + listOfNotNull(mail.messageId),
    )

    private fun forward(mail: MailContent): Draft = Draft(
        account = mail.key.account,
        subject = subjectOf(prefix = FORWARD, subject = mail.subject),
        text = linesOf(signOf(mail), "", "---", headOf(mail), mail.subject, "", mail.readable),
        attachments = mail.attachments,
    )

    private fun answeredOf(mail: MailContent): List<Person> = mail.replyTo.ifEmpty { listOfNotNull(mail.from) }

    private fun othersOf(mail: MailContent): List<Person> {
        val own = accounts.find(mail.key.account)?.run { person.address }
        val known = (answeredOf(mail).map(Person::address) + listOfNotNull(own)).map(String::lowercase)
        val others = (mail.to + mail.cc).filter { person -> person.address.lowercase() !in known }
        return others.distinctBy { person -> person.address.lowercase() }
    }

    private fun headOf(mail: MailContent): String {
        val calendar = MailCalendar()
        return listOfNotNull(mail.from?.written, mail.sentAt?.let(calendar::written)).joinToString(postfix = ":")
    }

    private fun signOf(mail: MailContent): String {
        val account = accounts.find(mail.key.account) ?: return ""
        val signature = account.sign
        return signature.block.takeIf { wishes.isSigning }.orEmpty()
    }

    private fun quoteOf(mail: MailContent): String {
        val quote = linesOf("", "", headOf(mail), quoted(mail.readable))
        return quote.takeIf { wishes.isQuoting }.orEmpty()
    }

    private fun linesOf(vararg lines: String): String = lines.joinToString(separator = "\n")

    private fun quoted(text: String): String = text.lines().joinToString(separator = "\n") { line -> "> $line" }

    private fun subjectOf(prefix: String, subject: String): String =
        "$prefix $subject".takeUnless { subject.startsWith(prefix, ignoreCase = true) } ?: subject

    private companion object {
        const val REPLY: String = "Re:"
        const val FORWARD: String = "Fwd:"
    }
}
