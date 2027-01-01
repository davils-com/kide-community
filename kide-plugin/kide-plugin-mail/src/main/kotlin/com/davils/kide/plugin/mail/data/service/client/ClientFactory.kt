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

package com.davils.kide.plugin.mail.data.service.client

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kourier.core.auth.CredentialsProvider
import com.davils.kourier.imap.ImapClient
import com.davils.kourier.smtp.SmtpClient

internal interface ClientFactory {
    fun imap(account: AccountRecord, credentials: CredentialsProvider): ImapClient

    fun smtp(account: AccountRecord, credentials: CredentialsProvider): SmtpClient
}
