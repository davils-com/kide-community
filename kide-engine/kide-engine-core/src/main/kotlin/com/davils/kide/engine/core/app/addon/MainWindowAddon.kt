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

package com.davils.kide.engine.core.app.addon

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.engine.core.app.addon.menubar.EngineMenu
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val ID: String = "com.davils.kide.main"

internal fun mainWindowAddon(
    host: Deferred<Host>,
    menu: EngineMenu,
): Addon<UnconfiguredBuilder, Unconfigured, EngineMenu> = createAddon(id = ID) {
    val windows = menu.windows
    val navigation = requires(Navigation)
    start {
        val running = host.await()
        val router = navigation.get().windows
        scope.launch { windows.follow() }
        scope.launch { menu.follow() }
        scope.launch {
            router.awaitEnd(windows)
            running.scope.launch { val _ = running.stop() }
        }
        menu
    }
}

private suspend fun WindowRouter.awaitEnd(engine: EngineWindows) {
    val _ = windows.first { open -> open.any(engine::isMain) }
    val _ = windows.first { open -> open.none(engine::isMain) }
    val _ = closeAll()
    val _ = windows.first { open -> open.isEmpty() }
}
