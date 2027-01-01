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
import com.davils.kide.plugin.mail.data.dto.account.ServerRecord
import com.davils.konnect.core.port.Port
import com.davils.kourier.core.auth.CredentialsProvider
import com.davils.kourier.core.security.MailSecurity
import com.davils.kourier.core.security.mailTls
import com.davils.kourier.imap.ImapClient
import com.davils.kourier.imap.imapClient
import com.davils.kourier.smtp.SmtpClient
import com.davils.kourier.smtp.smtpClient
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.tls.TlsContext
import com.davils.krypt.tls.trust.TrustSettingsBuilder
import kotlinx.coroutines.CoroutineScope

internal class KourierClients(
    private val scope: CoroutineScope,
    trust: TrustSettingsBuilder.() -> Unit = {},
) : ClientFactory {
    private val secured: TlsContext = mailTls(crypto = Crypto(), trust = trust)

    override fun imap(account: AccountRecord, credentials: CredentialsProvider): ImapClient = imapClient(scope) {
        credentialsProvider = credentials
        server {
            host = account.imap.host
            port = Port(account.imap.port)
            security = securityOf(account.imap)
            tls = secured
        }
    }

    override fun smtp(account: AccountRecord, credentials: CredentialsProvider): SmtpClient = smtpClient(scope) {
        credentialsProvider = credentials
        server {
            host = account.smtp.host
            port = Port(account.smtp.port)
            security = securityOf(account.smtp)
            tls = secured
        }
    }

    private fun securityOf(server: ServerRecord): MailSecurity =
        MailSecurity.StartTls.takeIf { server.isStartTls } ?: MailSecurity.Implicit
}
