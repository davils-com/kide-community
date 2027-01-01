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

package com.davils.kide.sdk.core.terminal

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.extension.Extensions
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kide.sdk.core.project.Project
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val PROVIDER: String = "terminals"

internal val TerminalProviders = extensionPoint<() -> Terminals?>(name = "kide.terminals.provider") { key { PROVIDER } }

internal val TerminalParts = extensionPoint<TerminalAddition>(name = "kide.terminals.parts") { key { part -> part.id } }

/**
 * Brings the plugin that offers terminals and the plugins that use them together. Kide installs it with
 * [terminalExchange]; a plugin uses [Terminals] instead.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public class TerminalExchange internal constructor(
    private val providers: Extensions<() -> Terminals?>,
    override val all: StateFlow<List<TerminalAddition>>,
) : Terminals, TerminalAdditions {
    override suspend fun open(project: Project, request: TerminalRequest): OpenedTerminal? {
        val provider = providers.values.value.firstOrNull() ?: return null
        val terminals = provider.value()
        return terminals?.open(project, request)
    }

    override fun toString(): String = "TerminalExchange(additions=${all.value.size})"

    /**
     * The addon that offers the exchange.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The id of the addon whose value is the [TerminalExchange].
         *
         * @since 1.0.0
         */
        public const val ADDON: String = "com.davils.kide.terminals"
    }
}

/**
 * Creates the addon through which plugins share terminals.
 *
 * @return the addon, for the host of Kide or of a test.
 * @since 1.0.0
 */
public fun terminalExchange(): Addon<UnconfiguredBuilder, Unconfigured, TerminalExchange> =
    createAddon(id = TerminalExchange.ADDON) {
        val providers = declare(TerminalProviders)
        val parts = declare(TerminalParts)
        start {
            val first = parts.values.value.map { part -> part.value }
            val all = parts.values.map { found -> found.map { part -> part.value } }
            TerminalExchange(providers, all.stateIn(scope, SharingStarted.Eagerly, first))
        }
    }
