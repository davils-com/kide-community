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

import com.davils.kaddon.archive.Archive
import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.data.dto.plugin.InstalledRecord
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.PublisherRecord
import com.davils.kide.engine.core.infrastructure.archive.Signature
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kide.sdk.manifest.icon.PluginIcons
import com.davils.kore.core.outcome.getOrNull

internal fun recordOf(plugin: StoredPlugin): PluginRecord {
    val manifest = plugin.archive?.manifest
    return PluginRecord(
        id = plugin.id,
        name = manifest?.name ?: plugin.id,
        version = plugin.installed.version,
        publisher = plugin.signature?.let(::publisherOf),
        icon = plugin.archive?.let(::iconOf),
        isEnabled = plugin.installed.isEnabled,
        fault = plugin.fault,
    )
}

internal fun candidateOf(archive: Archive, signature: Signature, installed: InstalledRecord?): CandidateRecord {
    val manifest = archive.manifest
    return CandidateRecord(
        id = manifest.id.value,
        name = manifest.name,
        version = manifest.version.toString(),
        description = manifest.description,
        publisher = publisherOf(signature),
        capabilities = manifest.capabilities.map { capability -> capability.name },
        icon = iconOf(archive),
        installedVersion = installed?.version,
        isTrusted = signature.isTrusted,
        isOtherPublisher = installed != null && installed.publisher != signature.fingerprint,
    )
}

private fun publisherOf(signature: Signature): PublisherRecord? {
    val certificate = signature.certificate ?: return null
    val subject = certificate.subject
    val fingerprint = signature.fingerprint.orEmpty()
    return PublisherRecord(name = subject.commonName ?: subject.rfc4514(), fingerprint = fingerprint)
}

private fun iconOf(archive: Archive): PluginIcon? {
    val bytes = archive.entries[PluginIcons.PATH] ?: return null
    val read = PluginIcon.read(bytes)
    return read.getOrNull()
}
