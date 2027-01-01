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

package com.davils.kide.plugin.mail.data.repository

import com.davils.kide.plugin.mail.data.mapper.AccountMapper
import com.davils.kide.plugin.mail.data.mapper.ProblemMapper
import com.davils.kide.plugin.mail.data.source.AccountSource
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class AccountRepository(
    source: AccountSource,
    private val account: AccountMapper = AccountMapper(),
    private val problem: ProblemMapper = ProblemMapper(),
) : Repository<AccountSource>(source) {
    private val changed: MutableStateFlow<Int> = MutableStateFlow(0)

    val accounts: LiveValue<List<Account>> = source.accounts.map { records -> account.toDomainList(records) }

    val logins: LiveValue<Int> = changed.asLiveValue()

    val isNotifying: Boolean get() = source.isNotifying

    fun find(id: String): Account? = accounts.current().firstOrNull { found -> found.id == id }

    suspend fun save(changed: Account): Problem? = source.save(account.toDto(changed))?.let(problem::toDomain)

    suspend fun prefer(id: String): Problem? = source.prefer(id)?.let(problem::toDomain)

    suspend fun keep(id: String, password: CharArray): Problem? {
        val fault = source.keep(id, password)
        changed.update(Int::inc)
        return fault?.let(problem::toDomain)
    }

    suspend fun remove(id: String): Problem? = source.remove(id)?.let(problem::toDomain)
}
