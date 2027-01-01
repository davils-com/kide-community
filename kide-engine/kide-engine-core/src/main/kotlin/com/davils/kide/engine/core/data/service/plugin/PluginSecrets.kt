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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kide.sdk.core.secret.SecretFailure
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kiro.application.addon.secret.SecretName
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.read
import com.davils.kiro.application.addon.secret.write
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.outcome.map
import com.davils.kore.core.outcome.mapFailure
import com.davils.krypt.core.SecretText

internal class PluginSecrets(private val vault: SecretVault) : Secrets {
    override suspend fun write(name: String, secret: CharArray): Outcome<Unit, SecretFailure> {
        val text = SecretText.adopt(secret.copyOf())
        val written = text.use { copy -> vault.write(name = SecretName(name), secret = copy) }
        return written.map { }.mapFailure(::failureOf)
    }

    override suspend fun <R> read(name: String, block: suspend (secret: CharArray) -> R): Outcome<R, SecretFailure> {
        val read = vault.read(SecretName(name)) { text -> text.reveal { secret -> block(secret) } }
        return read.mapFailure(::failureOf)
    }

    override suspend fun delete(name: String): Outcome<Boolean, SecretFailure> {
        val deleted = vault.delete(SecretName(name))
        return deleted.mapFailure(::failureOf)
    }

    suspend fun erase(id: String): Boolean {
        val listed = vault.list()
        val found = listed.getOrNull() ?: return false
        val names = found.map { description -> description.name }
        val own = names.filter { name -> name.value.startsWith("plugins/$id/") }
        return own.all { name -> vault.delete(name).getOrNull() != null }
    }
}
