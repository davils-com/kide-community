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
import com.davils.kaddon.archive.ArchiveReader
import com.davils.kaddon.archive.ArchiveSource
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.InstalledRecord
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.infrastructure.archive.PublisherVerifier
import com.davils.kide.engine.core.infrastructure.archive.Signature
import com.davils.kide.sdk.core.Capabilities
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.flatMap
import com.davils.kore.core.outcome.mapFailure
import kotlinx.io.bytestring.ByteString

internal class PluginGate(
    private val reader: ArchiveReader,
    private val verifier: PublisherVerifier,
    private val store: PluginStore,
    private val register: PluginRegister,
) {
    suspend fun open(bytes: ByteString): Outcome<Archive, PluginFault> {
        val read = reader.read(ArchiveSource.of(bytes))
        val opened = read.mapFailure(::faultOf)
        return opened.flatMap(::admitted)
    }

    suspend fun signature(archive: Archive): Outcome<Signature, PluginFault> {
        val inspected = verifier.inspect(archive)
        return inspected.mapFailure(::faultOf)
    }

    suspend fun stored(id: String, installed: InstalledRecord): StoredPlugin {
        val plugin = StoredPlugin(id = id, installed = installed)
        val bytes = store.read(installed.digest) ?: return plugin.copy(fault = PluginFault(FaultKind.Unreadable))
        return when (val opened = open(bytes)) {
            is Outcome.Success -> checked(plugin, opened.value)
            is Outcome.Failure -> plugin.copy(fault = opened.failure)
        }
    }

    suspend fun isKeepingSecrets(id: String, installed: InstalledRecord): Boolean {
        val archive = stored(id, installed).archive ?: return true
        return Capabilities.SECRETS in archive.manifest.capabilities
    }

    private fun admitted(archive: Archive): Outcome<Archive, PluginFault> {
        val id = archive.manifest.id.value
        val rivals = register.rivalsOf(id)
        val conflict = PluginFault(FaultKind.Conflict, plugins = rivals).takeUnless { rivals.isEmpty() }
        val fault = PluginFault(FaultKind.Blocked).takeIf { register.isPluginBlocked(id) } ?: conflict
        return fault?.let { found -> Outcome.Failure(found) } ?: Outcome.Success(archive)
    }

    private suspend fun checked(plugin: StoredPlugin, archive: Archive): StoredPlugin {
        val isSame = archive.digest.hex == plugin.installed.digest && archive.manifest.id.value == plugin.id
        if (!isSame) return plugin.copy(fault = PluginFault(FaultKind.Altered))
        val read = plugin.copy(archive = archive)
        return when (val outcome = signature(archive)) {
            is Outcome.Success -> trusted(read, outcome.value)
            is Outcome.Failure -> read.copy(fault = outcome.failure)
        }
    }

    private fun trusted(plugin: StoredPlugin, signature: Signature): StoredPlugin {
        val fault = PluginFault(FaultKind.Untrusted).takeUnless { signature.isTrusted }
        return plugin.copy(signature = signature, fault = fault)
    }
}
