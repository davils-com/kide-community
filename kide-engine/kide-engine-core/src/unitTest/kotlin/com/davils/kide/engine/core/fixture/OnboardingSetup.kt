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

package com.davils.kide.engine.core.fixture

import com.davils.kide.engine.core.app.addon.onboarding.onboardingControllerOf
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.mock.OnboardingMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.OnboardingRepository
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.navigation.appearance.ColorMode

internal class OnboardingSetup(
    val appearance: AppearanceMock = AppearanceMock(),
    val language: LanguageMock = LanguageMock(LanguageRecord(chosen = null, languages = EngineLanguages.all)),
) {
    val onboarding: OnboardingMock = OnboardingMock()
    val controller: OnboardingController = onboardingControllerOf(
        appearance = AppearanceRepository(appearance),
        language = LanguageRepository(language),
        onboarding = OnboardingRepository(onboarding),
    )

    fun mode(): ColorMode {
        val record = appearance.records.current()
        return record.mode
    }

    fun language(): String? {
        val record = language.records.current()
        return record.chosen
    }

    fun isKept(): Boolean = onboarding.isKept

    fun isCompleted(): Boolean {
        val record = onboarding.records.current()
        return record.isCompleted
    }
}
