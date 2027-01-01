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

package com.davils.kide.sdk.core.secret.internal

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.secret.SecretFailure
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kore.core.outcome.Outcome

private val RULE: Regex = Regex("[A-Za-z0-9]+(?:[._/-][A-Za-z0-9]+)*")

internal class OwnSecrets(private val plugin: AddonId, private val shared: Secrets) : Secrets {
    override suspend fun write(name: String, secret: CharArray): Outcome<Unit, SecretFailure> =
        shared.write(name = ownNameOf(name), secret = secret)

    override suspend fun <R> read(name: String, block: suspend (secret: CharArray) -> R): Outcome<R, SecretFailure> =
        shared.read(name = ownNameOf(name), block = block)

    override suspend fun delete(name: String): Outcome<Boolean, SecretFailure> = shared.delete(ownNameOf(name))

    override fun toString(): String = "Secrets(plugin=$plugin)"

    private fun ownNameOf(name: String): String {
        val isValid = name.length <= Secrets.MAX_NAME_LENGTH && RULE.matches(name)
        require(isValid) { "A name of a secret has letters, digits and single separators between them" }
        return "plugins/$plugin/$name"
    }
}
