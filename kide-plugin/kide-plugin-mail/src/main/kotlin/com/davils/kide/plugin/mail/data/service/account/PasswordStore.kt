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

package com.davils.kide.plugin.mail.data.service.account

import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kore.core.outcome.Outcome
import java.util.concurrent.ConcurrentHashMap

internal class PasswordStore(private val secrets: Secrets) {
    private val session: ConcurrentHashMap<String, CharArray> = ConcurrentHashMap()

    suspend fun read(id: String): CharArray? {
        val kept = session[id]
        if (kept != null) return kept.copyOf()
        return when (val found = secrets.read(nameOf(id)) { password -> password.copyOf() }) {
            is Outcome.Success -> found.value
            is Outcome.Failure -> null
        }
    }

    suspend fun write(id: String, password: CharArray): MailFault? {
        forget(id)
        return when (secrets.write(name = nameOf(id), secret = password)) {
            is Outcome.Success -> {
                null
            }

            is Outcome.Failure -> {
                session[id] = password.copyOf()
                MailFault.VaultClosed
            }
        }
    }

    suspend fun delete(id: String): Boolean {
        forget(id)
        return secrets.delete(nameOf(id)) is Outcome.Success
    }

    private fun forget(id: String) {
        session.remove(id)?.fill(Char(0))
    }

    private fun nameOf(id: String): String = "accounts/$id"
}
