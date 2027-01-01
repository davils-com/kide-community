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
import com.davils.kide.plugin.mail.data.dto.mail.FolderRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kiro.application.core.data.DataSource
import com.davils.kore.core.outcome.Outcome

internal interface FolderSource : DataSource {
    suspend fun folders(account: AccountRecord): Outcome<List<FolderRecord>, MailFault>

    suspend fun create(account: AccountRecord, folder: String): MailFault?

    suspend fun rename(account: AccountRecord, folder: String, name: String): MailFault?

    suspend fun delete(account: AccountRecord, folder: String): MailFault?

    suspend fun read(account: AccountRecord, folder: String): MailFault?
}
