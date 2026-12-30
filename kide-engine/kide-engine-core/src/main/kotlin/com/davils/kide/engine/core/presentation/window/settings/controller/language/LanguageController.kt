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

package com.davils.kide.engine.core.presentation.window.settings.controller.language

import com.davils.kide.engine.core.domain.usecase.language.ChooseLanguage
import com.davils.kide.engine.core.domain.usecase.language.WatchSpeech
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke

internal class LanguageController(
    private val watchSpeech: WatchSpeech,
    private val chooseLanguage: ChooseLanguage,
) : StatefulController<LanguageState>(initial = LanguageState(watchSpeech().current())) {
    override suspend fun onStart() {
        observe(watchSpeech().changes) { state, speech -> state.copy(speech = speech) }
    }

    fun speak(tag: String?) {
        launch {
            val isSaved = chooseLanguage(tag)
            update { state -> state.copy(isFailed = !isSaved) }
        }
    }
}
