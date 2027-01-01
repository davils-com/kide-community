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

package com.davils.kide.plugin.mail.data.source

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
import com.davils.kiro.application.core.data.DataSource
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.Flow

internal interface MailboxSource : DataSource {
    suspend fun unread(account: AccountRecord): Outcome<Long, MailFault>

    suspend fun mails(account: AccountRecord, query: QueryRecord): Outcome<ListRecord, MailFault>

    suspend fun mail(account: AccountRecord, place: PlaceRecord): Outcome<ContentRecord, MailFault>

    suspend fun mark(account: AccountRecord, places: List<PlaceRecord>, mark: MarkRecord): MailFault?

    suspend fun move(account: AccountRecord, places: List<PlaceRecord>, folder: String): MailFault?

    suspend fun erase(account: AccountRecord, places: List<PlaceRecord>): MailFault?

    suspend fun append(account: AccountRecord, folder: String, letter: LetterRecord): MailFault?

    suspend fun store(account: AccountRecord, folder: String, draft: DraftRecord): Outcome<PlaceRecord?, MailFault>

    fun changes(account: AccountRecord): Flow<ChangeRecord>
}
