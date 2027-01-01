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

package com.davils.kide.plugin.mail.data.service.mail

import com.davils.kide.plugin.mail.data.dto.account.AccountRecord
import com.davils.kide.plugin.mail.data.dto.account.CheckRecord
import com.davils.kide.plugin.mail.data.dto.mail.LetterRecord
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.service.client.MailClients
import com.davils.kide.plugin.mail.data.source.OutboxSource
import com.davils.kiro.application.core.data.Service
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

internal class SmtpOutboxService(private val clients: MailClients) : Service, OutboxSource {
    override suspend fun check(account: AccountRecord, password: CharArray?): CheckRecord {
        val pair = clients.trial(account, password)
        return try {
            coroutineScope {
                val incoming = async { failureOf(pair.imap.connect())?.let(::faultOf) }
                val outgoing = async { failureOf(pair.smtp.connect())?.let(::faultOf) }
                CheckRecord(incoming = incoming.await(), outgoing = outgoing.await())
            }
        } finally {
            withContext(NonCancellable) { pair.close() }
        }
    }

    override suspend fun send(account: AccountRecord, letter: LetterRecord): MailFault? =
        faultOf(clients.of(account).smtp.send(letter.mail))

    private fun <F> failureOf(outcome: Outcome<Unit, F>): F? = (outcome as? Outcome.Failure)?.failure
}
