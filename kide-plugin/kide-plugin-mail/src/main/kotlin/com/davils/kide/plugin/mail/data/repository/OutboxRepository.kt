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
import com.davils.kide.plugin.mail.data.mapper.CheckMapper
import com.davils.kide.plugin.mail.data.mapper.DraftMapper
import com.davils.kide.plugin.mail.data.mapper.ProblemMapper
import com.davils.kide.plugin.mail.data.source.OutboxSource
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.LoginCheck
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.data.Repository
import java.util.concurrent.ConcurrentHashMap
import kotlin.uuid.Uuid

internal class OutboxRepository(
    source: OutboxSource,
    private val record: AccountMapper = AccountMapper(),
    private val check: CheckMapper = CheckMapper(),
    private val problem: ProblemMapper = ProblemMapper(),
) : Repository<OutboxSource>(source) {
    private val drafts: ConcurrentHashMap<String, Draft> = ConcurrentHashMap()

    fun keep(draft: Draft): String {
        val id = "${Uuid.random()}"
        drafts[id] = draft
        return id
    }

    fun draft(id: String): Draft? = drafts[id]

    fun discard(id: String) {
        val _ = drafts.remove(id)
    }

    suspend fun check(account: Account, password: CharArray?): LoginCheck =
        check.toDomain(source.check(record.toDto(account), password))

    suspend fun send(account: Account, draft: Draft): Problem? {
        val letter = DraftMapper(account).toDto(draft)
        return source.send(record.toDto(account), letter)?.let(problem::toDomain)
    }
}
