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

package com.davils.kide.engine.core.presentation.window.settings

import com.davils.kide.engine.core.app.addon.settings.windowControllerOf
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.HeadingMock
import com.davils.kide.engine.core.data.repository.DraftRepository
import com.davils.kide.engine.core.data.repository.HeadingRepository
import com.davils.kide.engine.core.data.service.draft.AppearanceDraftService
import com.davils.kide.engine.core.data.service.draft.DraftService
import com.davils.kide.engine.core.fixture.EnglishHeadings
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.window.settings.controller.search.betterThan
import com.davils.kide.engine.core.presentation.window.settings.controller.search.shownOn
import com.davils.kide.engine.core.presentation.window.settings.controller.search.targetOn
import com.davils.kide.engine.core.texts.EngineTexts
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private const val FONT: String = "font"
private const val LARGE: Float = 1.5f

private fun controllerOf(source: HeadingMock, draft: DraftService = DraftService()): SettingsWindowController =
    windowControllerOf(headings = HeadingRepository(source), draft = DraftRepository(draft))

class SettingsWindowControllerTest : FunSpec({
    context("the search in the settings") {
        test("leaves only what matches on a page and names a better page than the open one") {
            val controller = controllerOf(HeadingMock(EnglishHeadings))
            started(controller) {
                controller.search(FONT)
                val state = controller.state.value.search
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
                val found = controller.state.value.search
                found.shownOn(LanguageRoute) shouldBe null
                found.shownOn(LogRoute) shouldBe emptySet()
                controller.search("  ")
                val blank = controller.state.value.search
                blank.isSearching shouldBe false
                blank.shownOn(LogRoute) shouldBe null
                blank.betterThan(LogRoute) shouldBe null
            }
        }

        test("stays on the page when nothing matches") {
            val controller = controllerOf(HeadingMock(EnglishHeadings))
            started(controller) {
                controller.search("nothing like this")
                val state = controller.state.value.search
                state.hits shouldBe emptyList()
                state.betterThan(LogRoute) shouldBe null
            }
        }

        test("aims at the chosen heading on its page until it is reached or the query changes") {
            val controller = controllerOf(HeadingMock(EnglishHeadings))
            started(controller) {
                controller.search(FONT)
                val searched = controller.state.value.search
                val hit = searched.hits.first()
                controller.choose(hit)
                val chosen = controller.state.value.search
                chosen.targetOn(AppearanceRoute) shouldBe hit.label
                chosen.targetOn(LogRoute) shouldBe null
                controller.arrive()
                controller.state.value.search.target shouldBe null
                controller.choose(hit)
                controller.search("log")
                controller.state.value.search.target shouldBe null
            }
        }

        test("follows the headings while plugins come and go") {
            val source = HeadingMock()
            val controller = controllerOf(source)
            started(controller) {
                controller.search(FONT)
                controller.state.value.search.hits shouldBe emptyList()
                source.kept.value = EnglishHeadings
                val _ = controller.state.first { state -> state.search.hits.size == 1 }
            }
        }
    }

    context("the changes in the settings") {
        test("are kept until the user applies them") {
            val draft = DraftService()
            val source = AppearanceMock()
            val controller = controllerOf(source = HeadingMock(), draft = draft)
            started(controller) {
                val _ = AppearanceDraftService(source = source, draft = draft).writeTextScale(LARGE)
                val _ = controller.state.first { state -> state.draft.isChanged }
                controller.apply()
                val _ = controller.state.first { state -> !state.draft.isChanged && !state.isApplying }
                source.records.current().textScale shouldBe LARGE
            }
        }

        test("are taken back when the user resets them") {
            val draft = DraftService()
            val source = AppearanceMock()
            val controller = controllerOf(source = HeadingMock(), draft = draft)
            started(controller) {
                val _ = AppearanceDraftService(source = source, draft = draft).writeTextScale(LARGE)
                val _ = controller.state.first { state -> state.draft.isChanged }
                controller.discard()
                val _ = controller.state.first { state -> !state.draft.isChanged }
                source.records.current().textScale shouldBe 1f
            }
        }

        test("stay when they are refused") {
            val draft = DraftService()
            val source = AppearanceMock(isWritable = false)
            val controller = controllerOf(source = HeadingMock(), draft = draft)
            started(controller) {
                val _ = AppearanceDraftService(source = source, draft = draft).writeTextScale(LARGE)
                val _ = controller.state.first { state -> state.draft.isChanged }
                controller.apply()
                val refused = controller.state.first { state -> state.draft.isFailed && !state.isApplying }
                refused.draft.changes shouldBe 1
            }
        }
    }
})
