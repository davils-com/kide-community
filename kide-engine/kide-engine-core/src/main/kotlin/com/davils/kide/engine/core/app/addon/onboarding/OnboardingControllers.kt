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

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.OnboardingRepository
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseColorScheme
import com.davils.kide.engine.core.domain.usecase.appearance.WatchDisplay
import com.davils.kide.engine.core.domain.usecase.language.ChooseLanguage
import com.davils.kide.engine.core.domain.usecase.language.WatchSpeech
import com.davils.kide.engine.core.domain.usecase.onboarding.FinishOnboarding
import com.davils.kide.engine.core.domain.usecase.onboarding.KeepOnboarding
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingController

internal fun onboardingControllerOf(
    appearance: AppearanceRepository,
    language: LanguageRepository,
    onboarding: OnboardingRepository,
): OnboardingController = OnboardingController(
    watchDisplay = WatchDisplay(appearance),
    watchSpeech = WatchSpeech(language),
    chooseColorScheme = ChooseColorScheme(appearance),
    chooseLanguage = ChooseLanguage(language),
    keepOnboarding = KeepOnboarding(onboarding),
    finishOnboarding = FinishOnboarding(onboarding),
)
