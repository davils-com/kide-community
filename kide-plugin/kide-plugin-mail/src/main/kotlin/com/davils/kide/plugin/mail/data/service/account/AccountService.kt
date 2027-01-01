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

package com.davils.kide.plugin.mail.data.service.account

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.dto.account.MailSettings
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.service.client.MailClients
import com.davils.kide.plugin.mail.data.source.AccountSource
import com.davils.kide.plugin.mail.infrastructure.isSaved
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.konfig.store.Config

internal class AccountService(
    private val config: Config<MailSettings>,
    private val passwords: PasswordStore,
    private val clients: MailClients,
) : Service, AccountSource {
    override val accounts: LiveValue<List<AccountRecord>> =
        config.value.asLiveValue().map { settings -> settings.accounts }

    override val isNotifying: Boolean get() = config.value.value.isNotifying

    override suspend fun save(account: AccountRecord): MailFault? = change { accounts ->
        val isKnown = accounts.any { found -> found.id == account.id }
        val replaced = accounts.map { found -> account.takeIf { found.id == account.id } ?: found }
        replaced + listOfNotNull(account.takeUnless { isKnown })
    }

    override suspend fun prefer(id: String): MailFault? =
        change { accounts -> accounts.sortedByDescending { found -> found.id == id } }

    override suspend fun keep(id: String, password: CharArray): MailFault? = passwords.write(id, password)

    override suspend fun remove(id: String): MailFault? {
        val unsaved = change { accounts -> accounts.filterNot { found -> found.id == id } }
        if (unsaved != null) return unsaved
        clients.close(id)
        return MailFault.PasswordLeft.takeUnless { passwords.delete(id) }
    }

    private suspend fun change(edit: (List<AccountRecord>) -> List<AccountRecord>): MailFault? {
        val result = config.update { settings -> settings.copy(accounts = edit(settings.accounts)) }
        return MailFault.Unsaved.takeUnless { result.isSaved }
    }
}
