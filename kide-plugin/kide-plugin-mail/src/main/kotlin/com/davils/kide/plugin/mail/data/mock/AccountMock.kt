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

package com.davils.kide.plugin.mail.data.mock

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.source.AccountSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class AccountMock(accounts: List<AccountRecord> = emptyList()) : Mock, AccountSource {
    private val kept: MutableStateFlow<List<AccountRecord>> = MutableStateFlow(accounts)

    override val accounts: LiveValue<List<AccountRecord>> = kept.asLiveValue()

    override val isNotifying: Boolean get() = false

    override suspend fun save(account: AccountRecord): MailFault? {
        kept.update { found -> found.filterNot { known -> known.id == account.id } + account }
        return null
    }

    override suspend fun prefer(id: String): MailFault? {
        kept.update { found -> found.sortedByDescending { known -> known.id == id } }
        return null
    }

    override suspend fun keep(id: String, password: CharArray): MailFault? = null

    override suspend fun remove(id: String): MailFault? {
        kept.update { found -> found.filterNot { known -> known.id == id } }
        return null
    }
}
