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

package com.davils.kide.engine.core.data.service

import com.davils.kide.engine.core.data.dto.OnboardingRecord
import com.davils.kide.engine.core.data.source.OnboardingSource
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.store.Config
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

internal val onboardingConfiguration: ConfigDefinition<OnboardingRecord> = configuration(id = "onboarding")

internal class OnboardingService(private val config: Config<OnboardingRecord>) : OnboardingSource, Service {
    private val progress: MutableStateFlow<OnboardingProgress> = MutableStateFlow(OnboardingProgress.Open)

    override val records: LiveValue<OnboardingRecord> =
        liveValueOf(changes = combine(config.value, progress, ::recordOf)) {
            recordOf(kept = config.value.value, progress = progress.value)
        }

    override suspend fun keep() {
        val _ = progress.compareAndSet(expect = OnboardingProgress.Open, update = OnboardingProgress.Leaving)
        withContext(NonCancellable) {
            val _ = config.update { record -> record.copy(isCompleted = true) }
        }
    }

    override suspend fun complete() {
        progress.value = OnboardingProgress.Finished
    }

    private fun recordOf(kept: OnboardingRecord, progress: OnboardingProgress): OnboardingRecord = when (progress) {
        OnboardingProgress.Open -> kept
        OnboardingProgress.Leaving -> kept.copy(isCompleted = false)
        OnboardingProgress.Finished -> kept.copy(isCompleted = true)
    }
}
