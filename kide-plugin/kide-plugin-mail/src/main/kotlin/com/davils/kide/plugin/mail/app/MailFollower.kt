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

package com.davils.kide.plugin.mail.app

import com.davils.kide.plugin.mail.data.repository.AccountRepository
import com.davils.kide.plugin.mail.data.repository.MailboxRepository
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.presentation.mailbox.MailRoute
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.Notices
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal class MailFollower(private val accounts: AccountRepository, private val mailbox: MailboxRepository) {
    suspend fun follow(notices: Notices) {
        coroutineScope {
            launch { watchAccounts() }
            launch { tell(notices) }
        }
    }

    private suspend fun watchAccounts() {
        val logins = combine(accounts.accounts.changes, accounts.logins.changes) { found, login -> found to login }
        logins.collectLatest { (found, _) ->
            val ids = found.mapTo(mutableSetOf(), Account::id)
            val activity = mailbox.activity.current()
            mailbox.forget(activity.unread.keys - ids)
            coroutineScope { found.forEach { account -> launch { mailbox.follow(account) } } }
        }
    }

    private suspend fun tell(notices: Notices) {
        var seen = mailbox.activity.current().arrived
        val arrivals = mailbox.activity.changes.map { activity -> activity.arrived }
        arrivals.distinctUntilChanged().collect { arrived ->
            if (arrived > seen && accounts.isNotifying) notices.show(Notice(MailTexts.arrived, route = MailRoute))
            seen = arrived
        }
    }
}
