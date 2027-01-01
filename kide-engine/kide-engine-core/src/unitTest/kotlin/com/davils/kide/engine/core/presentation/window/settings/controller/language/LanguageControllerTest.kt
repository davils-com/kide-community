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

import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.fixture.controller.languageControllerOf
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.texts.EngineLanguages
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private val record: LanguageRecord = LanguageRecord(chosen = null, languages = EngineLanguages.all)

class LanguageControllerTest : FunSpec({
    context("the controller of the language") {
        test("chooses a language") {
            val repository = LanguageRepository(LanguageMock(record))
            val controller = languageControllerOf(repository)
            started(controller) {
                controller.speak("fr")
                val _ = controller.state.first { state -> state.speech.language.value == "fr" }
            }
        }

        test("tells that a change was not saved and keeps the value") {
            val source = LanguageMock(record = record, isWritable = false)
            val controller = languageControllerOf(LanguageRepository(source))
            started(controller) {
                controller.speak("fr")
                val failed = controller.state.first { state -> state.isFailed }
                failed.speech.language.value shouldBe null
            }
        }
    }
})
