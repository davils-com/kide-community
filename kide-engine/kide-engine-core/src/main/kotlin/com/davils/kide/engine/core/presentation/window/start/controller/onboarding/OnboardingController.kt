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

package com.davils.kide.engine.core.presentation.window.start.controller.onboarding

import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseColorScheme
import com.davils.kide.engine.core.domain.usecase.appearance.WatchDisplay
import com.davils.kide.engine.core.domain.usecase.language.ChooseLanguage
import com.davils.kide.engine.core.domain.usecase.language.WatchSpeech
import com.davils.kide.engine.core.domain.usecase.onboarding.FinishOnboarding
import com.davils.kide.engine.core.domain.usecase.onboarding.KeepOnboarding
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke

internal class OnboardingController(
    private val watchDisplay: WatchDisplay,
    private val watchSpeech: WatchSpeech,
    private val chooseColorScheme: ChooseColorScheme,
    private val chooseLanguage: ChooseLanguage,
    private val keepOnboarding: KeepOnboarding,
    private val finishOnboarding: FinishOnboarding,
) : StatefulController<OnboardingState>(
    initial = OnboardingState(display = watchDisplay().current(), speech = watchSpeech().current()),
) {
    override suspend fun onStart() {
        observe(watchDisplay().changes) { state, display -> state.copy(display = display) }
        observe(watchSpeech().changes) { state, speech -> state.copy(speech = speech) }
    }

    override suspend fun onStop() {
        if (state.value.isLeaving) finishOnboarding()
    }

    fun next() {
        if (state.value.step.isLast) return depart()
        move(by = 1)
    }

    fun skip() {
        val skipped = state.value
        if (skipped.isLeaving) return
        depart()
        launch { restore(skipped) }
    }

    fun back() {
        move(by = -1)
    }

    fun show(step: OnboardingStep) {
        update { state -> state.copy(step = step, isFailed = false) }
    }

    fun leave() {
        launch { finishOnboarding() }
    }

    fun recolor(scheme: ColorScheme) {
        save { chooseColorScheme(scheme) }
    }

    fun speak(tag: String?) {
        save { chooseLanguage(tag) }
    }

    private fun move(by: Int) {
        update { state -> state.copy(step = state.step.moved(by), isFailed = false) }
    }

    private fun depart() {
        if (state.value.isLeaving) return
        update { state -> state.copy(isLeaving = true) }
        launch { keepOnboarding() }
    }

    private suspend fun restore(skipped: OnboardingState) {
        val isThemeOpen = skipped.step <= OnboardingStep.Theme && !skipped.display.scheme.isEnforced
        if (isThemeOpen) {
            val _ = chooseColorScheme(ColorScheme.System)
        }
        if (!skipped.speech.language.isEnforced) {
            val _ = chooseLanguage(null)
        }
    }

    private fun save(change: suspend () -> Boolean) {
        launch {
            val isSaved = change()
            update { state -> state.copy(isFailed = !isSaved) }
        }
    }
}
