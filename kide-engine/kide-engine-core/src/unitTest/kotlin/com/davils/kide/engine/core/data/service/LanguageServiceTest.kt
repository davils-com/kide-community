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

import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.running
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.core.Application
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 5.seconds

private fun Application.speech(): LanguageRepository {
    val addons = host.addons
    return LanguageRepository(LanguageService(addons.find(Translation).shouldNotBeNull()))
}

private suspend fun LanguageRepository.awaits(tag: String?) {
    val _ = withTimeout(PATIENCE) { speech.changes.first { speech -> speech.language.value == tag } }
}

class LanguageServiceTest : FunSpec({
    context("the language of the engine") {
        test("follows the system until the user chooses one, and again afterwards") {
            running(tempdir()) { application ->
                val speech = application.speech()
                val first = speech.speech.current()
                first.language.value shouldBe null
                speech.choose("pl") shouldBe true
                speech.awaits("pl")
                speech.choose(tag = null) shouldBe true
                speech.awaits(tag = null)
            }
        }

        test("offers every language by its own name and tells the drafts") {
            running(tempdir()) { application ->
                val speech = application.speech().speech.current()
                val options = speech.options
                options.find { option -> option.tag == "de" }?.name shouldBe "Deutsch"
                val reviewed = options.filterNot { option -> option.isDraft }
                reviewed.map { option -> option.tag } shouldContainExactlyInAnyOrder listOf("de", "en")
            }
        }

        test("stays as an administrator enforces it") {
            val shared = tempdir().enforcing(name = "language.yaml", text = "language: de")
            running(root = tempdir(), shared = shared) { application ->
                val speech = application.speech()
                val enforced = speech.speech.current()
                enforced.language.isEnforced shouldBe true
                speech.choose("fr") shouldBe false
            }
        }
    }
})
