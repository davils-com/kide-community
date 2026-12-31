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

package com.davils.kide.sdk.core.fixture

import com.davils.kaddon.core.LoadFailure
import com.davils.kaddon.core.UnloadReport
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonHandle
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.katalog.directories.HostPath
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.application.testing.testNavigation
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext
import java.io.File

internal suspend fun hosted(
    root: File,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend (navigation: TestNavigation) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    try {
        val navigation = navigationOf(scope = scope, root = root)
        withContext(dispatcher) { block(navigation) }
        val _ = navigation.stop()
    } finally {
        scope.cancel()
    }
}

private suspend fun navigationOf(scope: CoroutineScope, root: File): TestNavigation = testNavigation(
    scope = scope,
    host = {
        grants { _, _ -> true }
        install(FileSystem) { directories { portableRoot = HostPath.parse(root.absolutePath) } }
        install(Shortcuts)
        install(Config)
        install(CollectedPages)
        install(CollectedTray)
        install(CollectedTemplates)
        install(CollectedInjections)
        install(CollectedHandles)
        install(SharedProjectsAddon)
    },
) {
    windows(HomeWindow)
    destinations(Home)
}

internal suspend fun TestNavigation.unload(
    id: AddonId,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
): UnloadReport? {
    val unloaded = withContext(dispatcher) { host.unload(id) }
    return unloaded.getOrNull()
}

@Suppress("UNCHECKED_CAST")
internal suspend fun TestNavigation.load(plugin: Plugin<*>): Outcome<AddonHandle, LoadFailure> =
    host.load(plugin.addon() as Addon<UnconfiguredBuilder, Unconfigured, Any>)
