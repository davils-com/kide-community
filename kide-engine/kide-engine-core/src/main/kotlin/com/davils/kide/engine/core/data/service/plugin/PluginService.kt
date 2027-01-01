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
import com.davils.kaddon.loader.ArchiveLoader
import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.InstalledRecord
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.UnsignedRecord
import com.davils.kide.engine.core.data.source.plugin.PluginSource
import com.davils.kide.engine.core.infrastructure.archive.PublisherVerifier
import com.davils.kide.engine.core.infrastructure.archive.Signature
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.konfetti.core.EventBus
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.flatMap
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString

internal class PluginService(
    loader: ArchiveLoader,
    verifier: PublisherVerifier,
    private val store: PluginStore,
    private val register: PluginRegister,
    private val log: PluginLog,
    override val isSafeMode: Boolean = false,
) : PluginSource,
    Service {
    private val changing: Mutex = Mutex()
    private val list: PluginList = PluginList()
    private val runner: PluginRunner = PluginRunner(
        loader = loader,
        list = list,
        log = log,
        isSafeMode = isSafeMode,
    )
    private val gate: PluginGate = PluginGate(
        reader = loader.reader,
        verifier = verifier,
        store = store,
        register = register,
    )

    override val records: LiveValue<List<PluginRecord>> = list.records.asLiveValue()

    override val unsigned: LiveValue<UnsignedRecord> = register.unsigned

    suspend fun start() {
        changed {
            val unknown = register.installed.filterKeys { id -> list.find(id) == null }
            val stored = unknown.map { (id, installed) -> gate.stored(id, installed) }
            log.start(isSafeMode = isSafeMode, isUnsignedAllowed = register.isUnsignedAllowed)
            run(stored)
            list.records.value.forEach { record -> log.found(record) }
        }
    }

    suspend fun follow(events: EventBus) {
        runner.follow(events)
    }

    override suspend fun inspect(archive: ByteString): Outcome<CandidateRecord, PluginFault> {
        val opened = gate.open(archive)
        return opened.flatMap { read ->
            val signed = gate.signature(read)
            signed.flatMap { signature -> offered(read, signature) }
        }
    }

    override suspend fun install(archive: ByteString, isTrusting: Boolean): PluginFault? = changed {
        when (val opened = gate.open(archive)) {
            is Outcome.Success -> {
                val fault = admit(opened.value, isTrusting)
                log.installed(opened.value, fault)
                fault
            }

            is Outcome.Failure -> {
                log.refused(opened.failure)
                opened.failure
            }
        }
    }

    override suspend fun enable(id: String, isEnabled: Boolean): PluginFault? = changed {
        val installed = register.installed[id]?.copy(isEnabled = isEnabled)
        installed?.let { plugin ->
            val fault = switch(id = id, installed = plugin)
            log.enabled(id = id, isEnabled = isEnabled, fault = fault)
            fault
        }
    }

    override suspend fun allowUnsigned(isAllowed: Boolean): PluginFault? = changed {
        val fault = PluginFault(FaultKind.NotSaved).takeUnless { register.allowUnsigned(isAllowed) }
        log.unsigned(isAllowed = isAllowed, fault = fault)
        if (fault == null) review()
        fault
    }

    override suspend fun uninstall(id: String, isErasing: Boolean): PluginFault? = changed {
        register.installed[id]?.let { installed ->
            val isForgotten = !isErasing || !gate.isKeepingSecrets(id, installed) || store.forget(id)
            val kept = PluginFault(FaultKind.NotSaved).takeUnless { isForgotten }
            val fault = kept ?: runner.unload(id) ?: remove(id, installed.digest, isErasing)
            log.uninstalled(id = id, isErasing = isErasing, fault = fault)
            fault
        }
    }

    override fun crashed(id: String, failure: String) {
        list.crash(id)
        log.crashed(plugin = id, failure = failure)
    }

    private fun offered(archive: Archive, signature: Signature): Outcome<CandidateRecord, PluginFault> {
        val isRefused = !signature.isTrusted && !register.isUserTrustAllowed
        if (isRefused) return Outcome.Failure(PluginFault(FaultKind.Untrusted))
        val installed = register.installed[archive.manifest.id.value]
        return Outcome.Success(candidateOf(archive = archive, signature = signature, installed = installed))
    }

    private suspend fun admit(archive: Archive, isTrusting: Boolean): PluginFault? =
        when (val outcome = gate.signature(archive)) {
            is Outcome.Success -> accept(archive = archive, signature = outcome.value, isTrusting = isTrusting)
            is Outcome.Failure -> outcome.failure
        }

    private suspend fun accept(archive: Archive, signature: Signature, isTrusting: Boolean): PluginFault? {
        val isRefused = !signature.isTrusted && !(isTrusting && register.trust(signature))
        if (isRefused) return PluginFault(FaultKind.Untrusted)
        if (!signature.isTrusted) log.trusted(signature)
        val fault = replace(archive, signature.copy(isTrusted = true))
        if (fault != null) register.forgetUnused()
        return fault
    }

    private suspend fun replace(archive: Archive, signature: Signature): PluginFault? {
        val manifest = archive.manifest
        val digest = archive.digest.hex
        val installed = InstalledRecord(
            version = manifest.version.toString(),
            digest = digest,
            publisher = signature.fingerprint,
        )
        val plugin = StoredPlugin(
            id = manifest.id.value,
            installed = installed,
            archive = archive,
            signature = signature,
        )
        val old = register.installed[plugin.id]
        val isStored = store.write(digest, archive.bytes)
        val refused = PluginFault(FaultKind.NotSaved).takeUnless { isStored } ?: runner.unload(plugin.id)
        val fault = refused ?: runner.load(plugin) ?: saved(plugin.id, installed)
        if (refused == null && fault != null) restore(id = plugin.id, old = old)
        discard(old?.digest.takeIf { fault == null } ?: digest)
        return fault
    }

    private suspend fun run(plugins: List<StoredPlugin>) {
        plugins.forEach { plugin -> list.show(recordOf(plugin)) }
        runner.loadAll(plugins.filter { plugin -> plugin.installed.isEnabled && plugin.fault == null })
    }

    private suspend fun review() {
        val running = list.records.value.filter { record -> record.isRunning && record.publisher == null }
        val refused = running.takeUnless { register.isUnsignedAllowed }.orEmpty()
        refused.forEach { record -> runner.halt(record.id) }
        val waiting = list.records.value.filter { record ->
            val kind = record.fault?.kind
            record.isEnabled && !record.isRunning && (kind == null || kind in RECONSIDERED)
        }
        val ids = waiting.map { record -> record.id }
        val installed = register.installed.filterKeys { id -> id in ids }
        run(installed.map { (id, plugin) -> gate.stored(id, plugin) })
    }

    private suspend fun discard(digest: String) {
        val isUsed = register.installed.values.any { installed -> installed.digest == digest }
        if (!isUsed) store.delete(digest)
    }

    private suspend fun restore(id: String, old: InstalledRecord?) {
        val _ = runner.unload(id)
        list.hide(id)
        old?.let { installed -> activate(gate.stored(id, installed)) }
    }

    private suspend fun switch(id: String, installed: InstalledRecord): PluginFault? {
        val stopped = runner.unload(id).takeUnless { installed.isEnabled }
        val fault = stopped ?: saved(id, installed)
        return fault ?: activate(gate.stored(id, installed))
    }

    private suspend fun activate(plugin: StoredPlugin): PluginFault? {
        list.show(recordOf(plugin))
        val isRun = plugin.installed.isEnabled && plugin.fault == null
        if (!isRun) return plugin.fault
        return runner.load(plugin)
    }

    private suspend fun remove(id: String, digest: String, isErasing: Boolean): PluginFault? {
        if (!register.remove(id)) return PluginFault(FaultKind.NotSaved)
        list.hide(id)
        val isDeleted = store.delete(digest)
        val isErased = !isErasing || store.erase(id)
        return PluginFault(FaultKind.NotSaved).takeUnless { isDeleted && isErased }
    }

    private suspend fun saved(id: String, installed: InstalledRecord): PluginFault? =
        PluginFault(FaultKind.NotSaved).takeUnless { register.put(id, installed) }

    private suspend fun <T> changed(change: suspend () -> T): T =
        withContext(NonCancellable) { changing.withLock { change() } }

    private companion object {
        val RECONSIDERED: Set<FaultKind> = setOf(FaultKind.Unsigned, FaultKind.MissingPlugin)
    }
}
