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
import com.davils.kide.engine.core.app.EngineContainer
import com.davils.kide.engine.core.app.OnboardingGate
import com.davils.kide.engine.core.app.addon.project.EngineKinds
import com.davils.kide.engine.core.app.module.Follower
import com.davils.kide.engine.core.domain.usecase.onboarding.WatchOnboarding
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.core.domain.invoke
import com.davils.kiro.application.core.kontext.Kontext
import com.davils.kontext.core.Container
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val ID: String = "com.davils.kide.main"

internal typealias MainWindowAddon = Addon<UnconfiguredBuilder, Unconfigured, EngineContainer>

internal fun mainWindowAddon(engine: EngineContainer): MainWindowAddon = createAddon(id = ID) {
    val container = requires(Kontext)
    val navigation = requires(Navigation)
    start {
        val opened = container.get()
        val router = navigation.get()
        opened.take(router)
        engine.open(opened)
        val running = opened.await<Host>()
        val kinds = opened.await<EngineKinds>()
        opened.awaitAll<Follower>().forEach { follower -> scope.launch { follower.follow() } }
        scope.launch {
            router.windows.awaitEnd(kinds)
            running.scope.launch { val _ = running.stop() }
        }
        engine
    }
}

private suspend fun Container.take(router: Router) {
    val _ = declare(router.appearance)
    val _ = declare(router.themes)
    val _ = declare(router.windows)
    val watch = await<WatchOnboarding>()
    await<OnboardingGate>().tell(watch().current())
}

private suspend fun WindowRouter.awaitEnd(kinds: EngineKinds) {
    val _ = windows.first { open -> open.any(kinds::isMain) }
    val _ = windows.first { open -> open.none(kinds::isMain) }
    val _ = closeAll()
    val _ = windows.first { open -> open.isEmpty() }
}
