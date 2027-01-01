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

import com.davils.kide.plugin.mail.data.dto.mail.FlagRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.dto.mail.MarkRecord
import com.davils.kide.plugin.mail.data.dto.mail.PlaceRecord
import com.davils.kide.plugin.mail.data.dto.mail.QueryRecord
import com.davils.kide.plugin.mail.data.mapper.AccountMapper
import com.davils.kide.plugin.mail.data.mapper.ContentMapper
import com.davils.kide.plugin.mail.data.mapper.DraftMapper
import com.davils.kide.plugin.mail.data.mapper.ProblemMapper
import com.davils.kide.plugin.mail.data.mapper.SummaryMapper
import com.davils.kide.plugin.mail.data.source.MailboxSource
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.MailActivity
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailMark
import com.davils.kide.plugin.mail.domain.model.mail.MailPage
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.map
import com.davils.kore.core.outcome.mapFailure
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class MailboxRepository(
    source: MailboxSource,
    private val record: AccountMapper = AccountMapper(),
    private val problem: ProblemMapper = ProblemMapper(),
) : Repository<MailboxSource>(source) {
    private val news: MutableStateFlow<MailActivity> = MutableStateFlow(MailActivity())

    val activity: LiveValue<MailActivity> = news.asLiveValue()

    suspend fun mails(
        account: Account,
        folder: String,
        text: String,
        filter: MailFilter,
        offset: Int,
    ): Outcome<MailPage, Problem> {
        val query = QueryRecord(
            folder = folder,
            text = text,
            isUnreadOnly = filter == MailFilter.Unread,
            isFlaggedOnly = filter == MailFilter.Flagged,
            offset = offset,
        )
        val read = source.mails(record.toDto(account), query)
        val page = read.map { found ->
            MailPage(mails = SummaryMapper(account.id).toDomainList(found.mails), total = found.total)
        }
        return page.mapFailure(problem::toDomain)
    }

    suspend fun mail(account: Account, key: MailKey): Outcome<MailContent, Problem> {
        val read = source.mail(record.toDto(account), placeOf(key))
        val content = read.map(ContentMapper(account.id)::toDomain)
        return content.mapFailure(problem::toDomain)
    }

    suspend fun mark(account: Account, keys: List<MailKey>, mark: MailMark, isSet: Boolean): Problem? = problemOf(
        source.mark(
            account = record.toDto(account),
            places = keys.map(::placeOf),
            mark = MarkRecord(flag = FLAGS.getValue(mark), isSet = isSet),
        ),
    )

    suspend fun move(account: Account, keys: List<MailKey>, folder: String): Problem? =
        problemOf(source.move(account = record.toDto(account), places = keys.map(::placeOf), folder = folder))

    suspend fun erase(account: Account, keys: List<MailKey>): Problem? =
        problemOf(source.erase(record.toDto(account), keys.map(::placeOf)))

    suspend fun store(account: Account, folder: String, draft: Draft): Outcome<MailKey?, Problem> {
        val written = DraftMapper(account).toDraft(draft)
        val stored = source.store(account = record.toDto(account), folder = folder, draft = written)
        val key = stored.map { place -> place?.let { found -> keyOf(account, found) } }
        return key.mapFailure(problem::toDomain)
    }

    suspend fun append(account: Account, folder: String, draft: Draft): Problem? {
        val letter = DraftMapper(account).toDto(draft)
        return problemOf(source.append(account = record.toDto(account), folder = folder, letter = letter))
    }

    suspend fun follow(account: Account) {
        counted(account)
        source.changes(record.toDto(account)).collectLatest { change ->
            news.update { found ->
                found.copy(
                    revision = found.revision + 1,
                    arrived = found.arrived + change.arrived,
                    offline = found.offline - account.id + setOf(account.id).filter { change.isInterrupted },
                )
            }
            counted(account)
        }
    }

    fun forget(accounts: Set<String>) {
        news.update { found -> found.copy(unread = found.unread - accounts, offline = found.offline - accounts) }
    }

    private suspend fun counted(account: Account) {
        while (isWaiting(account)) delay(RETRY)
    }

    private suspend fun isWaiting(account: Account): Boolean {
        val read = when (val counted = source.unread(record.toDto(account))) {
            is Outcome.Success -> counted.value
            is Outcome.Failure -> return isMissing(account, counted.failure)
        }
        news.update { found ->
            found.copy(unread = found.unread + (account.id to read), offline = found.offline - account.id)
        }
        return false
    }

    private fun isMissing(account: Account, fault: MailFault): Boolean {
        news.update { found -> found.copy(offline = found.offline + account.id) }
        return fault in PASSING
    }

    private fun problemOf(fault: MailFault?): Problem? = fault?.let(problem::toDomain)

    private fun placeOf(key: MailKey): PlaceRecord =
        PlaceRecord(folder = key.folder, validity = key.validity, uid = key.uid)

    private fun keyOf(account: Account, place: PlaceRecord): MailKey =
        MailKey(account = account.id, folder = place.folder, validity = place.validity, uid = place.uid)

    private companion object {
        val RETRY: Duration = 30.seconds
        val PASSING: Set<MailFault> = setOf(MailFault.Offline, MailFault.TimedOut, MailFault.Busy)
        val FLAGS: Map<MailMark, FlagRecord> = mapOf(
            MailMark.Read to FlagRecord.Seen,
            MailMark.Flagged to FlagRecord.Flagged,
            MailMark.Answered to FlagRecord.Answered,
        )
    }
}
