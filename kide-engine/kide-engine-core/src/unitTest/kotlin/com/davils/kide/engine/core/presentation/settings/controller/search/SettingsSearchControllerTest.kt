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

package com.davils.kide.engine.core.presentation.settings.controller.search

import com.davils.kide.engine.core.app.addon.settings.searchControllerOf
import com.davils.kide.engine.core.data.mock.HeadingMock
import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.fixture.EnglishHeadings
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.settings.AppearanceRoute
import com.davils.kide.engine.core.presentation.settings.LanguageRoute
import com.davils.kide.engine.core.presentation.settings.LogRoute
import com.davils.kide.engine.core.texts.EngineTexts
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private const val FONT: String = "font"

private fun controllerOf(source: HeadingMock): SettingsSearchController = searchControllerOf(HeadingRepository(source))

class SettingsSearchControllerTest : FunSpec({
    context("the search in the settings") {
        test("leaves only what matches on a page and names a better page than the open one") {
            val controller = controllerOf(HeadingMock(EnglishHeadings))
            started(controller) {
                controller.search(FONT)
                val state = controller.state.value
                state.hits.map { heading -> heading.text } shouldBe listOf("Font size")
                state.shownOn(AppearanceRoute) shouldBe setOf(EngineTexts.settings.appearance.fontSize.label)
                state.betterThan(AppearanceRoute) shouldBe null
                state.betterThan(LogRoute) shouldBe AppearanceRoute
            }
        }

        test("keeps a page whole whose title matches, and every page without a query") {
            val controller = controllerOf(HeadingMock(EnglishHeadings))
            started(controller) {
                controller.search("LÁNGUAGE")
                val found = controller.state.value
                found.shownOn(LanguageRoute) shouldBe null
                found.shownOn(LogRoute) shouldBe emptySet()
                controller.search("  ")
                val blank = controller.state.value
                blank.isSearching shouldBe false
                blank.shownOn(LogRoute) shouldBe null
                blank.betterThan(LogRoute) shouldBe null
            }
        }

        test("stays on the page when nothing matches") {
            val controller = controllerOf(HeadingMock(EnglishHeadings))
            started(controller) {
                controller.search("nothing like this")
                val state = controller.state.value
                state.hits shouldBe emptyList()
                state.betterThan(LogRoute) shouldBe null
            }
        }

        test("aims at the chosen heading on its page until it is reached or the query changes") {
            val controller = controllerOf(HeadingMock(EnglishHeadings))
            started(controller) {
                controller.search(FONT)
                val searched = controller.state.value
                val hit = searched.hits.first()
                controller.choose(hit)
                val chosen = controller.state.value
                chosen.targetOn(AppearanceRoute) shouldBe hit.label
                chosen.targetOn(LogRoute) shouldBe null
                controller.arrive()
                controller.state.value.target shouldBe null
                controller.choose(hit)
                controller.search("log")
                controller.state.value.target shouldBe null
            }
        }

        test("follows the headings while plugins come and go") {
            val source = HeadingMock()
            val controller = controllerOf(source)
            started(controller) {
                controller.search(FONT)
                controller.state.value.hits shouldBe emptyList()
                source.kept.value = EnglishHeadings
                val _ = controller.state.first { state -> state.hits.size == 1 }
            }
        }
    }
})
