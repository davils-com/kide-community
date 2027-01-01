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

package com.davils.kide.plugin.mail.domain.usecase.mail

import com.davils.kide.plugin.mail.data.repository.AccountRepository
import com.davils.kide.plugin.mail.data.repository.MailboxRepository
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.folder.EnsureFolder
import com.davils.kide.plugin.mail.domain.usecase.folder.EnsureFolderInput
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kore.core.outcome.Outcome

internal class ArchiveMail(
    private val accounts: AccountRepository,
    private val mailbox: MailboxRepository,
    private val ensure: EnsureFolder,
) : UseCase<List<MailKey>, Problem?> {
    override suspend fun invoke(input: List<MailKey>): Problem? {
        val account = input.firstOrNull()?.let { key -> accounts.find(key.account) } ?: return Problem.Gone
        return when (val archive = ensure(EnsureFolderInput(account, FolderRole.Archive))) {
            is Outcome.Failure -> archive.failure
            is Outcome.Success -> mailbox.move(account = account, keys = input, folder = archive.value)
        }
    }
}
