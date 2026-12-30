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

package com.davils.kide.engine.core.presentation.window.settings.controller.plugin

import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.domain.usecase.plugin.AllowUnsignedPlugins
import com.davils.kide.engine.core.domain.usecase.plugin.EnablePlugin
import com.davils.kide.engine.core.domain.usecase.plugin.EnablePluginInput
import com.davils.kide.engine.core.domain.usecase.plugin.InspectPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.InstallPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.InstallPluginInput
import com.davils.kide.engine.core.domain.usecase.plugin.UninstallPlugin
import com.davils.kide.engine.core.domain.usecase.plugin.UninstallPluginInput
import com.davils.kide.engine.core.domain.usecase.plugin.WatchPlugins
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.extension
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString

internal class PluginsController(
    private val watchPlugins: WatchPlugins,
    private val inspectPlugin: InspectPlugin,
    private val installPlugin: InstallPlugin,
    private val enablePlugin: EnablePlugin,
    private val uninstallPlugin: UninstallPlugin,
    private val allowUnsignedPlugins: AllowUnsignedPlugins,
) : StatefulController<PluginsState>(initial = PluginsState(watchPlugins().current())) {
    override suspend fun onStart() {
        observe(watchPlugins().changes) { state, overview -> state.copy(overview = overview) }
    }

    fun offer(files: List<TransferFile>): Boolean {
        val file = files.singleOrNull()?.takeIf { found -> found.extension == ARCHIVE }
        val isTaken = file != null && !state.value.isBusy
        if (isTaken) work { read(file) }
        return isTaken
    }

    fun install() {
        val offer = state.value.offer ?: return
        val input = InstallPluginInput(archive = offer.archive, isTrusting = !offer.candidate.isTrusted)
        update { state -> state.copy(offer = null) }
        work { refuse(installPlugin(input)) }
    }

    fun enable(plugin: InstalledPlugin, isEnabled: Boolean) {
        work { refuse(enablePlugin(EnablePluginInput(id = plugin.id, isEnabled = isEnabled))) }
    }

    fun allowUnsigned(isAllowed: Boolean) {
        update { state -> state.copy(isAsking = isAllowed) }
        if (!isAllowed) work { refuse(allowUnsignedPlugins(false)) }
    }

    fun confirmUnsigned() {
        update { state -> state.copy(isAsking = false) }
        work { refuse(allowUnsignedPlugins(true)) }
    }

    fun leave(plugin: InstalledPlugin) {
        update { state -> state.copy(leaving = plugin) }
    }

    fun uninstall(isErasing: Boolean) {
        val plugin = state.value.leaving ?: return
        update { state -> state.copy(leaving = null) }
        work { refuse(uninstallPlugin(UninstallPluginInput(id = plugin.id, isErasing = isErasing))) }
    }

    fun dismiss() {
        update { state -> state.copy(offer = null, leaving = null, isAsking = false) }
    }

    private suspend fun read(file: TransferFile) {
        when (val read = file.readBytes(state.value.overview.largest)) {
            is Outcome.Success -> inspect(ByteString(read.value))
            is Outcome.Failure -> refuse(Refusal(reasonOf(read.failure)))
        }
    }

    private suspend fun inspect(archive: ByteString) {
        when (val inspected = inspectPlugin(archive)) {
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
        launch {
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
