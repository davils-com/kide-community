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
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.folder.EnsureFolder
import com.davils.kide.plugin.mail.domain.usecase.folder.EnsureFolderInput
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kore.core.outcome.Outcome

internal class SaveDraft(
    private val accounts: AccountRepository,
    private val mailbox: MailboxRepository,
    private val ensure: EnsureFolder,
) : UseCase<Draft, Outcome<MailKey?, Problem>> {
    override suspend fun invoke(input: Draft): Outcome<MailKey?, Problem> {
        val account = accounts.find(input.account) ?: return Outcome.Failure(Problem.Gone)
        return when (val folder = ensure(EnsureFolderInput(account, FolderRole.Drafts))) {
            is Outcome.Failure -> folder
            is Outcome.Success -> stored(account = account, folder = folder.value, draft = input)
        }
    }

    private suspend fun stored(account: Account, folder: String, draft: Draft): Outcome<MailKey?, Problem> {
        val stored = mailbox.store(account = account, folder = folder, draft = draft)
        val before = draft.stored ?: return stored
        if (stored is Outcome.Success) {
            accounts.find(before.account)?.let { owner ->
                val _ = mailbox.erase(owner, listOf(before))
            }
        }
        return stored
    }
}
