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

package com.davils.kide.engine.core.presentation.window.settings.controller.theme

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeRecord
import com.davils.kide.engine.core.data.dto.theme.ThemeText
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.ThemeMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeOverview
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kide.engine.core.domain.model.appearance.theme.of
import com.davils.kide.engine.core.fixture.Night
import com.davils.kide.engine.core.fixture.NightRecord
import com.davils.kide.engine.core.fixture.StudioRecord
import com.davils.kide.engine.core.fixture.TextFile
import com.davils.kide.engine.core.fixture.controller.themesControllerOf
import com.davils.kide.engine.core.fixture.started
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private const val LARGEST: Int = 65_536

private val CHOSEN: AppearanceRecord =
    AppearanceRecord(textScale = 1f, interfaceScale = 1f, darkTheme = NightRecord.id)

private suspend fun controlled(
    themes: ThemeMock = ThemeMock(records = listOf(NightRecord, StudioRecord)),
    appearance: AppearanceMock = AppearanceMock(),
    block: suspend (ThemesController) -> Unit,
) {
    val controller = themesControllerOf(ThemeRepository(themes), AppearanceRepository(appearance))
    started(controller) { block(controller) }
}

private val ThemesController.overview: ThemeOverview
    get() {
        val current = state.value
        return current.overview
    }

private fun ThemesController.themeOf(record: ThemeRecord): Theme =
    overview.themes.first { theme -> theme.id == record.id }

private suspend fun ThemesController.opened(): Theme {
    val found = state.first { state -> state.edited != null }
    return checkNotNull(found.edited)
}

private fun namesOf(records: List<ThemeRecord>): List<String> = records.map { record -> record.scheme.name }

private suspend fun ThemesController.told(): ThemeProblem? = state.first { state -> state.problem != null }.problem

private fun fileOf(text: String): TextFile = TextFile(name = "night.yaml", text = text)

class ThemesControllerTest : FunSpec({
    context("the controller of the themes") {
        test("chooses a theme for its appearance, and the one of Kide by naming none") {
            val appearance = AppearanceMock()
            controlled(appearance = appearance) { controller ->
                controller.choose(controller.themeOf(NightRecord))
                val chosen = appearance.records.changes.first { record -> record.darkTheme == NightRecord.id }
                chosen.lightTheme shouldBe null
                val dark = controller.overview.of(isDark = true)
                val builtIn = dark.first(Theme::isBuiltIn)
                controller.choose(builtIn)
                val _ = appearance.records.changes.first { record -> record.darkTheme == null }
            }
        }

        test("opens a new theme for changes and keeps them") {
            val themes = ThemeMock()
            controlled(themes) { controller ->
                controller.create(Night)
                controller.opened().scheme shouldBe Night
                controller.change(controller.themeOf(NightRecord).copy(scheme = Night.copy(name = "Late night")))
                val _ = themes.records.changes.first { records -> "Late night" in namesOf(records) }
                controller.close()
                controller.state.value.edited shouldBe null
                controller.edit(controller.themeOf(NightRecord))
                controller.state.value.editing shouldBe NightRecord.id
            }
        }

        test("leaves a theme that is deleted, and the editor with it") {
            val appearance = AppearanceMock(CHOSEN)
            controlled(appearance = appearance) { controller ->
                controller.edit(controller.themeOf(NightRecord))
                controller.remove(controller.themeOf(NightRecord))
                val _ = appearance.records.changes.first { record -> record.darkTheme == null }
                val state = controller.state.first { state -> state.overview.themes.none(Theme::isOwn) }
                state.edited shouldBe null
            }
        }

        test("changes and deletes nothing that is not of the user") {
            val themes = ThemeMock(records = listOf(StudioRecord))
            controlled(themes) { controller ->
                controller.remove(controller.themeOf(StudioRecord))
                controller.told() shouldBe ThemeProblem.NotSaved
                themes.records.current().last() shouldBe StudioRecord
            }
        }

        test("says that a theme was not saved") {
            controlled(ThemeMock(isWritable = false)) { controller ->
                controller.create(Night)
                controller.told() shouldBe ThemeProblem.NotSaved
                controller.report(null)
                controller.state.value.problem shouldBe null
            }
        }
    }

    context("a file with a theme") {
        test("is imported and opened") {
            val themes = ThemeMock(texts = mapOf("good" to ThemeText.Read(Night)))
            controlled(themes) { controller ->
                controller.take(emptyList())
                controller.take(listOf(fileOf("good")))
                controller.opened().scheme shouldBe Night
                controller.textOf(controller.themeOf(NightRecord)) shouldBe "name: Night"
            }
        }

        test("is refused with its reason") {
            val problems = mapOf(
                "new" to ThemeProblem.Newer,
                "bad" to ThemeProblem.Invalid,
                "x".repeat(LARGEST + 1) to ThemeProblem.TooLarge,
            )
            controlled(ThemeMock(texts = mapOf("new" to ThemeText.Newer))) { controller ->
                problems.forEach { [text, problem] ->
                    controller.report(null)
                    controller.take(listOf(fileOf(text)))
                    controller.told() shouldBe problem
                }
            }
            val locked = ThemeMock(isWritable = false, texts = mapOf("good" to ThemeText.Read(Night)))
            controlled(locked) { controller ->
                controller.take(listOf(fileOf("good")))
                controller.told() shouldBe ThemeProblem.NotSaved
            }
        }
    }
})
