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
import com.davils.kide.plugin.mail.data.dto.mail.ChangeRecord
import com.davils.kide.plugin.mail.data.dto.mail.ContentRecord
import com.davils.kide.plugin.mail.data.dto.mail.DraftRecord
import com.davils.kide.plugin.mail.data.dto.mail.LetterRecord
import com.davils.kide.plugin.mail.data.dto.mail.ListRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.dto.mail.MarkRecord
import com.davils.kide.plugin.mail.data.dto.mail.PlaceRecord
import com.davils.kide.plugin.mail.data.dto.mail.QueryRecord
import com.davils.kide.plugin.mail.data.source.MailboxSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

internal class MailboxMock : Mock, MailboxSource {
    override suspend fun unread(account: AccountRecord): Outcome<Long, MailFault> = Outcome.Success(0)

    override suspend fun mails(account: AccountRecord, query: QueryRecord): Outcome<ListRecord, MailFault> =
        Outcome.Success(ListRecord(mails = emptyList(), total = 0))

    override suspend fun mail(account: AccountRecord, place: PlaceRecord): Outcome<ContentRecord, MailFault> =
        Outcome.Failure(MailFault.Gone)

    override suspend fun mark(account: AccountRecord, places: List<PlaceRecord>, mark: MarkRecord): MailFault? = null

    override suspend fun move(account: AccountRecord, places: List<PlaceRecord>, folder: String): MailFault? = null

    override suspend fun erase(account: AccountRecord, places: List<PlaceRecord>): MailFault? = null

    override suspend fun append(account: AccountRecord, folder: String, letter: LetterRecord): MailFault? = null

    override suspend fun store(
        account: AccountRecord,
        folder: String,
        draft: DraftRecord,
    ): Outcome<PlaceRecord?, MailFault> = Outcome.Success(null)

    override fun changes(account: AccountRecord): Flow<ChangeRecord> = emptyFlow()
}
