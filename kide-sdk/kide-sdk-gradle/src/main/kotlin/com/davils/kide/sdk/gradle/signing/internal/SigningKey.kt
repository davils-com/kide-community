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

package com.davils.kide.sdk.gradle.signing.internal

import org.gradle.api.GradleException
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.CertPath
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

private const val X509: String = "X.509"

internal class SigningKey private constructor(val key: PrivateKey, val path: CertPath) {
    companion object {
        fun read(store: File, password: String, alias: String?, keyPassword: String): SigningKey {
            val opened = refusing("The key store $store cannot be opened with this password") {
                KeyStore.getInstance(store, password.toCharArray())
            }
            val name = alias ?: aliasOf(opened)
            val key = refusing("The key $name cannot be read with this password") {
                opened.getKey(name, keyPassword.toCharArray())
            }
            val usable = key as? PrivateKey ?: throw GradleException("The key store has no key $name")
            val chain = opened.getCertificateChain(name).filterIsInstance<X509Certificate>()
            val certificate = chain.first()
            refusing("The certificate of $name is valid from ${certificate.notBefore} to ${certificate.notAfter}") {
                certificate.checkValidity()
            }
            val factory = CertificateFactory.getInstance(X509)
            return SigningKey(key = usable, path = factory.generateCertPath(chain))
        }

        private fun aliasOf(store: KeyStore): String {
            val names = store.aliases().toList()
            val keys = names.filter(store::isKeyEntry)
            return keys.singleOrNull() ?: throw GradleException("Name the key to sign with as alias, one of $keys")
        }

        private fun <T> refusing(message: String, block: () -> T): T {
            val result = runCatching(block)
            val failure = result.exceptionOrNull() ?: return result.getOrThrow()
            val isExpected = failure is GeneralSecurityException || failure is IOException
            throw failure.takeUnless { isExpected } ?: GradleException(message, failure)
        }
    }
}
