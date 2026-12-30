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

package com.davils.kide.engine.core.presentation.window.settings.slot

import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.presentation.window.settings.controller.language.LanguageController
import com.davils.kide.engine.core.presentation.window.settings.controller.language.LanguageState
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.language.LanguagePage
import com.davils.kide.sdk.core.page.language.LanguagePageState
import com.davils.kide.sdk.core.page.language.PageLanguage
import kotlinx.coroutines.flow.StateFlow

internal class PluginLanguagePage(
    private val link: PageLink<LanguagePageState>,
    private val access: PageAccess,
    private val controller: LanguageController,
) : LanguagePage {
    override val state: StateFlow<LanguagePageState> get() = link.state

    override fun speak(tag: String?) {
        link.change(access) {
            val speech = controller.state.value.speech
            val isOffered = tag == null || speech.options.any { option -> option.tag == tag }
            if (isOffered && !speech.language.isEnforced) controller.speak(tag)
        }
    }
}

internal fun sharedOf(state: LanguageState): LanguagePageState = LanguagePageState(
    language = state.speech.language.shared { tag -> tag },
    languages = state.speech.options.map { option -> PageLanguage(tag = option.tag, name = option.name) },
)
