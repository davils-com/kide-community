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

package com.davils.kide.sdk.core.plugin.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonLookup
import com.davils.kaddon.core.addon.Dependency
import com.davils.kaddon.core.service.Capability
import com.davils.kaddon.manifest.AddonManifest
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.Capabilities
import com.davils.kide.sdk.core.notice.Notices
import com.davils.kide.sdk.core.plugin.DataFolders
import com.davils.kide.sdk.core.plugin.PluginData
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kide.sdk.core.secret.internal.OwnSecrets
import com.davils.kide.sdk.core.terminal.TerminalExchange
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.konfetti.core.EventBus
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CoroutineScope

internal class PluginOffer(
    private val addon: AddonContext,
    val manifest: AddonManifest,
    val windows: WindowRouter,
    val notices: Notices,
    private val shared: Dependency<FileSystem>,
    private val opened: Dependency<Projects>?,
    private val kept: Dependency<Secrets>?,
    private val folders: DataFolders?,
    private val exchange: Dependency<TerminalExchange>?,
) {
    val scope: CoroutineScope get() = addon.scope

    val files: FileSystem
        get() {
            check(Capabilities.FILES in manifest.capabilities) { missing(Capabilities.FILES) }
            return shared.get()
        }

    val projects: Projects
        get() {
            val found = checkNotNull(opened) { missing(Capabilities.PROJECTS) }
            return found.get()
        }

    val secrets: Secrets
        get() {
            val found = checkNotNull(kept) { missing(Capabilities.SECRETS) }
            return OwnSecrets(plugin = manifest.id, shared = found.get())
        }

    val data: Path = Path.parse("data://plugins/${manifest.id}")

    val place: PluginData
        get() {
            check(Capabilities.FILES in manifest.capabilities) { missing(Capabilities.FILES) }
            return OfferedData(path = data, folder = folders?.folderOf(data))
        }

    val terminals: TerminalExchange
        get() {
            val found = checkNotNull(exchange) { missing(Capabilities.TERMINALS) }
            return found.get()
        }

    val log: Logger get() = addon.logger

    val events: EventBus get() = addon.events

    val plugins: AddonLookup get() = addon.addons

    private fun missing(capability: Capability): String =
        missingCapability(plugin = manifest.id, capability = capability)
}
