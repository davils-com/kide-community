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

package com.davils.kide.engine.core.presentation.settings.controller.plugin

import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.extension
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.io.bytestring.ByteString

internal class PluginsController(private val repository: PluginRepository, private val scope: CoroutineScope) :
    Controller<PluginsState>(
        initial = PluginsState(
            plugins = repository.current(),
            isSafeMode = repository.isSafeMode,
            isUnsignedAllowed = repository.isUnsignedAllowed,
        ),
    ) {
    init {
        val _ = scope.launch {
            repository.plugins.collect { plugins -> update { state -> state.copy(plugins = plugins) } }
        }
    }

    fun offer(files: List<TransferFile>): Boolean {
        val file = files.singleOrNull()?.takeIf { found -> found.extension == ARCHIVE }
        val isTaken = file != null && !state.value.isBusy
        if (isTaken) work { read(file) }
        return isTaken
    }

    fun install() {
        val offer = state.value.offer ?: return
        update { state -> state.copy(offer = null) }
        work { refuse(repository.install(archive = offer.archive, isTrusting = !offer.candidate.isTrusted)) }
    }

    fun enable(plugin: InstalledPlugin, isEnabled: Boolean) {
        work { refuse(repository.enable(id = plugin.id, isEnabled = isEnabled)) }
    }

    fun leave(plugin: InstalledPlugin) {
        update { state -> state.copy(leaving = plugin) }
    }

    fun uninstall(isErasing: Boolean) {
        val plugin = state.value.leaving ?: return
        update { state -> state.copy(leaving = null) }
        work { refuse(repository.uninstall(id = plugin.id, isErasing = isErasing)) }
    }

    fun dismiss() {
        update { state -> state.copy(offer = null, leaving = null) }
    }

    private suspend fun read(file: TransferFile) {
        when (val read = file.readBytes(repository.largest)) {
            is Outcome.Success -> inspect(ByteString(read.value))
            is Outcome.Failure -> refuse(Refusal(reasonOf(read.failure)))
        }
    }

    private suspend fun inspect(archive: ByteString) {
        when (val inspected = repository.inspect(archive)) {
            is Outcome.Success -> update { state -> state.copy(offer = PluginOffer(inspected.value, archive)) }
            is Outcome.Failure -> refuse(inspected.failure)
        }
    }

    private fun reasonOf(refusal: TransferRefusal): RefusalReason = when (refusal) {
        TransferRefusal.TooLarge -> RefusalReason.TooLarge
        TransferRefusal.Unreadable -> RefusalReason.Unreadable
    }

    private fun refuse(refusal: Refusal?) {
        update { state -> state.copy(refusal = refusal) }
    }

    private fun work(action: suspend () -> Unit) {
        update { state -> state.copy(isBusy = true, refusal = null) }
        val _ = scope.launch {
            try {
                action()
            } finally {
                update { state -> state.copy(isBusy = false) }
            }
        }
    }

    companion object {
        const val ARCHIVE: String = "jar"
    }
}
