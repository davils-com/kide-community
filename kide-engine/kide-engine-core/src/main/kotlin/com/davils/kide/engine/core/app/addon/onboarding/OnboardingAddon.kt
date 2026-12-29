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

package com.davils.kide.engine.core.app.addon.onboarding

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.engine.core.data.repository.OnboardingRepository
import com.davils.kide.engine.core.data.service.OnboardingService
import com.davils.kide.engine.core.data.service.onboardingConfiguration
import com.davils.kide.engine.core.domain.usecase.onboarding.WatchOnboarding
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.core.domain.invoke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private const val ID: String = "com.davils.kide.onboarding"

internal typealias OnboardingAddon = Addon<UnconfiguredBuilder, Unconfigured, OnboardingRepository>

internal fun onboardingAddon(onboardingDue: MutableStateFlow<Boolean>): OnboardingAddon = createAddon(id = ID) {
    val configs = requires(Config)
    start {
        val config = configs.get().await(onboardingConfiguration)
        val repository = OnboardingRepository(OnboardingService(config))
        val due = WatchOnboarding(repository)()
        onboardingDue.value = due.current()
        scope.launch { due.changes.collect { isWanted -> onboardingDue.value = isWanted } }
        repository
    }
}
