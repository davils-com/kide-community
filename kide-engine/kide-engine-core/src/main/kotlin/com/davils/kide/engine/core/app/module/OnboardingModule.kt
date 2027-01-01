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

package com.davils.kide.engine.core.app.module

import com.davils.kide.engine.core.app.OnboardingGate
import com.davils.kide.engine.core.data.mock.OnboardingMock
import com.davils.kide.engine.core.data.repository.OnboardingRepository
import com.davils.kide.engine.core.data.service.OnboardingService
import com.davils.kide.engine.core.data.service.onboardingConfiguration
import com.davils.kide.engine.core.data.source.OnboardingSource
import com.davils.kide.engine.core.domain.usecase.onboarding.WatchOnboarding
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.core.domain.invoke
import com.davils.kiro.application.core.kontext.Profiles
import com.davils.kontext.core.Module
import com.davils.kontext.core.Qualifier
import com.davils.kontext.core.definition.bind
import com.davils.kontext.core.definition.factoryOf
import com.davils.kontext.core.definition.singleOf
import com.davils.kontext.core.module

internal val onboardingModule: Module = module("kide.onboarding") {
    variant(Profiles.LIVE) {
        singleAsync(eager = true) { get<Configs>().await(onboardingConfiguration) }
        singleOf(::OnboardingService).bind<OnboardingSource>()
    }
    variant(Profiles.MOCK) { single<OnboardingSource> { OnboardingMock(isCompleted = true) } }
    singleOf(::OnboardingRepository)
    factoryOf(::WatchOnboarding)
    single(Qualifier("kide.onboarding")) {
        val watch = get<WatchOnboarding>()
        val gate = get<OnboardingGate>()
        Follower { watch().changes.collect(gate::tell) }
    }
}
