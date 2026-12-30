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

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kide.engine.core.data.dto.plugin.InstalledRecord
import com.davils.kide.engine.core.data.dto.plugin.RegisterRecord
import com.davils.kide.engine.core.data.dto.plugin.UnsignedRecord
import com.davils.kide.engine.core.infrastructure.archive.PublisherTrust
import com.davils.kide.engine.core.infrastructure.archive.Signature
import com.davils.kide.engine.core.infrastructure.isSaved
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.store.Config
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.encoding.Base64
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.x509.Certificate
import com.davils.krypt.x509.Certificates
import kotlinx.coroutines.flow.map

private const val POLICY: String = "policy"
private const val UNSIGNED: String = "unsigned"

internal val pluginsConfiguration: ConfigDefinition<RegisterRecord> = configuration(id = "plugins")

internal class PluginRegister(
    private val config: Config<RegisterRecord>,
    private val isUnsignedRequested: Boolean = false,
) : PublisherTrust {
    private val certificates: Certificates = Certificates(Crypto())
    private val current: RegisterRecord get() = config.value.value

    val installed: Map<String, InstalledRecord> get() = current.installed

    val isUserTrustAllowed: Boolean
        get() = enforced("userTrust", current.policy.isUserTrustAllowed, unset = true)

    val unsigned: LiveValue<UnsignedRecord> =
        liveValueOf(changes = config.value.map(::unsignedOf)) { unsignedOf(config.value.value) }

    override val isUnsignedAllowed: Boolean get() = unsigned.current().isAllowed

    override fun anchors(): List<Certificate> {
        val named = enforced("publishers", current.policy.publishers, unset = emptyList())
        val chosen = current.publishers.filterKeys { isUserTrustAllowed }
        val anchors = named.flatMap(::administered) + chosen.values.mapNotNull(::trusted)
        return anchors.filter { certificate -> certificate.publicKey != null }
    }

    override fun isBlocked(fingerprint: String): Boolean {
        val blocked = enforced("blockedPublishers", current.policy.blockedPublishers, unset = emptyList())
        return blocked.any { found ->
            val plain = found.replace(oldValue = ":", newValue = "")
            plain.equals(fingerprint, ignoreCase = true)
        }
    }

    fun isPluginBlocked(id: String): Boolean =
        id in enforced("blockedPlugins", current.policy.blockedPlugins, unset = emptyList())

    fun rivalsOf(id: String): List<String> =
        installed.keys.filter { found -> found != id && settingsNameOf(found) == settingsNameOf(id) }

    suspend fun trust(signature: Signature): Boolean {
        val certificate = signature.certificate.takeIf { isUserTrustAllowed } ?: return false
        val publisher = signature.fingerprint.orEmpty() to Base64.encode(certificate.encoded)
        return save { record -> record.copy(publishers = record.publishers + publisher) }
    }

    suspend fun allowUnsigned(isAllowed: Boolean): Boolean =
        save { record -> record.copy(isUnsignedAllowed = isAllowed) }

    suspend fun forgetUnused() {
        val _ = save(::used)
    }

    suspend fun put(id: String, plugin: InstalledRecord): Boolean =
        save { record -> record.copy(installed = record.installed + (id to plugin)) }

    suspend fun remove(id: String): Boolean = save { record -> used(record.copy(installed = record.installed - id)) }

    private fun unsignedOf(record: RegisterRecord): UnsignedRecord = UnsignedRecord(
        isChosen = record.isUnsignedAllowed,
        isRequested = isUnsignedRequested,
        isForbidden = !enforced(UNSIGNED, record.policy.isUnsignedAllowed, unset = true),
        isEnforced = config.isEnforced(JsonPointer.of(UNSIGNED)),
    )

    private suspend fun save(change: (RegisterRecord) -> RegisterRecord): Boolean {
        val result = config.update(transform = change)
        return result.isSaved
    }

    private fun used(record: RegisterRecord): RegisterRecord {
        val needed = record.installed.values.mapTo(mutableSetOf()) { plugin -> plugin.publisher }
        return record.copy(publishers = record.publishers.filterKeys { fingerprint -> fingerprint in needed })
    }

    private fun <T> enforced(name: String, value: T, unset: T): T {
        if (config.isEnforced(JsonPointer.of(POLICY, name))) return value
        return unset
    }

    private fun administered(pem: String): List<Certificate> {
        val decoded = certificates.decodePem(pem)
        return decoded.getOrNull().orEmpty()
    }

    private fun trusted(encoded: String): Certificate? {
        val bytes = Base64.decode(encoded)
        val decoded = bytes.getOrNull()?.let(certificates::decode)
        return decoded?.getOrNull()
    }
}
