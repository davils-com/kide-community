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
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.list.MailStretch
import com.davils.kide.plugin.mail.domain.model.mail.MailPage
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.model.mail.isShared
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal class LoadMails(
    private val accounts: AccountRepository,
    private val mailbox: MailboxRepository,
) : UseCase<LoadMailsInput, Outcome<MailPage, Problem>> {
    override suspend fun invoke(input: LoadMailsInput): Outcome<MailPage, Problem> {
        if (input.folder.isShared) return shared(input)
        val account = accounts.find(input.folder.account)
        return account?.let { found -> pageOf(found, input) } ?: Outcome.Failure(Problem.Gone)
    }

    private suspend fun shared(input: LoadMailsInput): Outcome<MailPage, Problem> {
        val all = accounts.accounts.current()
        val offline = mailbox.activity.current().offline
        val reachable = all.filter { account -> account.id !in offline }.ifEmpty { all }
        val loaded = coroutineScope {
            val loading = reachable.map { account -> async { account to pageOf(account, input) } }
            loading.awaitAll()
        }
        val stretches = loaded.mapNotNull { (account, page) ->
            val found = page as? Outcome.Success
            found?.let { success -> MailStretch(start = startOf(account, input), page = success.value) }
        }
        val failed = loaded.firstNotNullOfOrNull { (_, page) -> (page as? Outcome.Failure)?.failure }
        val problem = failed ?: Problem.Offline.takeIf { reachable.size < all.size }
        if (stretches.isEmpty()) return Outcome.Failure(problem ?: Problem.Gone)
        return Outcome.Success(MailStretch.merged(stretches, problem))
    }

    private suspend fun pageOf(account: Account, input: LoadMailsInput): Outcome<MailPage, Problem> = mailbox.mails(
        account = account,
        folder = input.folder.name,
        text = input.text,
        filter = input.filter,
        offset = startOf(account, input),
    )

    private fun startOf(account: Account, input: LoadMailsInput): Int = input.loaded[account.id] ?: 0
}
