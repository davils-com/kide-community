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
import com.davils.kide.plugin.mail.data.service.account.PasswordStore
import com.davils.kourier.core.auth.CredentialsProvider
import com.davils.kourier.core.auth.MailCredentials
import com.davils.krypt.core.SecretText
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class MailClients(private val factory: ClientFactory, private val passwords: PasswordStore) {
    private val open: MutableMap<String, ClientPair> = mutableMapOf()
    private val mutex: Mutex = Mutex()

    suspend fun of(account: AccountRecord): ClientPair = mutex.withLock {
        val present = open[account.id]
        if (present != null && present.account == account) return@withLock present
        present?.close()
        val created = pairOf(account) { passwords.read(account.id) }
        open[account.id] = created
        created
    }

    fun trial(account: AccountRecord, password: CharArray?): ClientPair =
        pairOf(account) { password?.copyOf() ?: passwords.read(account.id) }

    suspend fun close(id: String) {
        mutex.withLock { open.remove(id)?.close() }
    }

    suspend fun close() {
        mutex.withLock {
            open.values.forEach { pair -> pair.close() }
            open.clear()
        }
    }

    private fun pairOf(account: AccountRecord, password: suspend () -> CharArray?): ClientPair {
        val credentials = CredentialsProvider {
            val found = checkNotNull(password()) { "There is no password" }
            MailCredentials.Password(username = account.user, password = SecretText.adopt(found))
        }
        return ClientPair(
            account = account,
            imap = factory.imap(account, credentials),
            smtp = factory.smtp(account, credentials),
        )
    }
}
