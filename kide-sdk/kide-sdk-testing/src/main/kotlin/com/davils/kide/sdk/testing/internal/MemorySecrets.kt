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

package com.davils.kide.sdk.testing.internal

import com.davils.kide.sdk.core.secret.SecretFailure
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kore.core.outcome.Outcome
import java.util.concurrent.ConcurrentHashMap

internal class MemorySecrets : Secrets {
    private val kept: MutableMap<String, CharArray> = ConcurrentHashMap()

    override suspend fun write(name: String, secret: CharArray): Outcome<Unit, SecretFailure> {
        kept[name] = secret.copyOf()
        return Outcome.Success(Unit)
    }

    override suspend fun <R> read(name: String, block: suspend (secret: CharArray) -> R): Outcome<R, SecretFailure> {
        val lent = kept[name]?.copyOf() ?: return Outcome.Failure(SecretFailure.NotFound)
        try {
            return Outcome.Success(block(lent))
        } finally {
            lent.fill('\u0000')
        }
    }

    override suspend fun delete(name: String): Outcome<Boolean, SecretFailure> =
        Outcome.Success(kept.remove(name) != null)
}
