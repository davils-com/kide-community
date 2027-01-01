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
import com.davils.kide.plugin.mail.data.repository.MailboxRepository
import com.davils.kide.plugin.mail.data.repository.OutboxRepository
import com.davils.kide.plugin.mail.data.repository.PreferenceRepository
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.newMessageId
import com.davils.kide.plugin.mail.domain.model.draft.Delivery
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailMark
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.contact.KeepContacts
import com.davils.kide.plugin.mail.domain.usecase.folder.EnsureFolder
import com.davils.kide.plugin.mail.domain.usecase.folder.EnsureFolderInput
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kore.core.outcome.Outcome

internal class SendMail(
    private val accounts: AccountRepository,
    private val mailbox: MailboxRepository,
    private val outbox: OutboxRepository,
    private val keep: KeepContacts,
    private val ensure: EnsureFolder,
    private val preferences: PreferenceRepository,
) : UseCase<Draft, Delivery> {
    override suspend fun invoke(input: Draft): Delivery {
        val account = accounts.find(input.account)
        val obstacle = obstacleOf(input)
        if (account == null || obstacle != null) return Delivery(isSent = false, problem = obstacle ?: Problem.Gone)
        return sent(account = account, draft = input.copy(messageId = account.newMessageId()))
    }

    private suspend fun sent(account: Account, draft: Draft): Delivery {
        val problem = outbox.send(account, draft)
        val isSent = problem == null || problem == Problem.PartlyRefused
        if (!isSent) return Delivery(isSent = false, problem = problem)
        if (problem == null && preferences.preferences.current().isKeeping) {
            val _ = keep(draft.recipients)
        }
        draft.answered?.let { key ->
            val _ = mailbox.mark(account = account, keys = listOf(key), mark = MailMark.Answered, isSet = true)
        }
        draft.stored?.let { key -> forget(key) }
        val uncopied = Problem.NotCopied.takeIf { account.isCopying && !isCopied(account, draft) }
        return Delivery(isSent = true, problem = problem ?: uncopied)
    }

    private suspend fun forget(key: MailKey) {
        val owner = accounts.find(key.account) ?: return
        val _ = mailbox.erase(owner, listOf(key))
    }

    private fun obstacleOf(draft: Draft): Problem? {
        val problems = listOf(
            Problem.NoRecipient to draft.recipients.isEmpty(),
            Problem.InvalidAddress to draft.recipients.any { person -> !person.isValid },
        )
        return problems.firstOrNull { (_, isMet) -> isMet }?.first
    }

    private suspend fun isCopied(account: Account, draft: Draft): Boolean {
        val sent = ensure(EnsureFolderInput(account, FolderRole.Sent)) as? Outcome.Success ?: return false
        return mailbox.append(account = account, folder = sent.value, draft = draft) == null
    }
}
