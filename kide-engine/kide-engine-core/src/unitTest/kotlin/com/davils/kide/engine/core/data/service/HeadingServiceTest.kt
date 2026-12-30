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

import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.window.settings.AppearanceRoute
import com.davils.kide.engine.core.presentation.window.settings.SettingsHeadings
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.core.domain.asLiveValue
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 5.seconds

class HeadingServiceTest : FunSpec({
    context("the headings") {
        test("are in the language of the application and follow it") {
            running(tempdir()) { application ->
                val addons = application.host.addons
                val translator = addons.find(Translation).shouldNotBeNull()
                val pages = MutableStateFlow(SettingsHeadings).asLiveValue()
                val headings = HeadingRepository(HeadingService(pages = pages, formats = translator.formats)).headings
                LanguageService(translator).write("de") shouldBe true
                val german = withTimeout(PATIENCE) {
                    headings.changes.first { found -> found.any { heading -> heading.text == "Schriftgröße" } }
                }
                val title = german.single { heading -> heading.isTitle && heading.route == AppearanceRoute }
                title.text shouldBe "Darstellung"
                headings.current() shouldBe german
            }
        }
    }
})
