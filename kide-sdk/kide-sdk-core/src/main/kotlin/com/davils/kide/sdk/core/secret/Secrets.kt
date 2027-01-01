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

package com.davils.kide.sdk.core.secret

import com.davils.kide.sdk.core.plugin.PluginScope
import com.davils.kide.sdk.core.service.service
import com.davils.kore.core.outcome.Outcome

/**
 * Keeps the passwords, tokens and keys of a plugin, encrypted with a key in the keychain of the system. A plugin gets
 * it as `secrets` in its `start`, with the capability `kide.secrets`.
 *
 * ```
 * secrets.write(name = "accounts/work", secret = password)
 * secrets.read("accounts/work") { password -> connect(password) }
 * ```
 *
 * A plugin sees only the secrets it wrote itself. They outlive an update and are deleted when the user removes the
 * plugin with its data.
 *
 * A name has letters, digits and single `.`, `_`, `-` or `/` between them, at most [MAX_NAME_LENGTH] characters. It is
 * no secret: the log and the audit trail of Kide show it, so it holds neither a password nor the address of a person.
 *
 * The first access may ask the user to unlock the keychain and waits for the answer. Every failure is a value.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface Secrets {
    /**
     * Writes a secret over the one that is there.
     *
     * @param name its name.
     * @param secret the secret, which the caller keeps and overwrites.
     * @return nothing, or why it was not written.
     * @throws IllegalArgumentException if [name] breaks the rule.
     * @since 1.0.0
     */
    public suspend fun write(name: String, secret: CharArray): Outcome<Unit, SecretFailure>

    /**
     * Lends a secret to [block] and overwrites it afterwards.
     *
     * @param R the result of [block].
     * @param name its name.
     * @param block uses the secret and does not keep it.
     * @return what [block] returns, or why the secret could not be read.
     * @throws IllegalArgumentException if [name] breaks the rule.
     * @since 1.0.0
     */
    public suspend fun <R> read(name: String, block: suspend (secret: CharArray) -> R): Outcome<R, SecretFailure>

    /**
     * Deletes a secret.
     *
     * @param name its name.
     * @return whether there was one, or why it could not be deleted.
     * @throws IllegalArgumentException if [name] breaks the rule.
     * @since 1.0.0
     */
    public suspend fun delete(name: String): Outcome<Boolean, SecretFailure>

    /**
     * The addon that offers the secrets.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the addon whose value is the [Secrets] of all plugins. A plugin uses `secrets` instead, which
         * keeps to its own.
         *
         * @since 1.0.0
         */
        public const val ADDON: String = "com.davils.kide.secrets"

        /**
         * How many characters a name has at most.
         *
         * @since 1.0.0
         */
        public const val MAX_NAME_LENGTH: Int = 100
    }
}

/**
 * The passwords, tokens and keys of the plugin, encrypted. It sees those of no other plugin.
 *
 * @throws IllegalStateException if the manifest does not name the capability `kide.secrets`.
 * @since 1.0.0
 */
public val PluginScope.secrets: Secrets get() = service()
