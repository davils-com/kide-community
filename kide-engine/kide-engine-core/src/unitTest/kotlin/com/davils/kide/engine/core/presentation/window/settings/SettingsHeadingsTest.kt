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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.mock.ThemeMock
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.fixture.AskedLabels
import com.davils.kide.engine.core.fixture.PingRecord
import com.davils.kide.engine.core.fixture.controller.appearanceControllerOf
import com.davils.kide.engine.core.fixture.controller.languageControllerOf
import com.davils.kide.engine.core.fixture.controller.logControllerOf
import com.davils.kide.engine.core.fixture.controller.pluginsControllerOf
import com.davils.kide.engine.core.fixture.controller.themesControllerOf
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.window.settings.composable.search.LocalSearchedPage
import com.davils.kide.engine.core.presentation.window.settings.composable.search.SearchedPage
import com.davils.kide.engine.core.presentation.window.settings.page.AppearancePage
import com.davils.kide.engine.core.presentation.window.settings.page.LanguagePage
import com.davils.kide.engine.core.presentation.window.settings.page.LogPage
import com.davils.kide.engine.core.presentation.window.settings.page.PluginsPage
import com.davils.kide.engine.core.presentation.window.settings.page.ThemesPage
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun reportedBy(route: Route): Set<Message> {
    val labels = SettingsHeadings.getValue(route)
    return labels.drop(1).toSet()
}

@OptIn(ExperimentalTestApi::class)
private suspend fun <C : Controller> headingsOn(controller: C, page: @Composable (C) -> Unit): Set<Message> {
    val asked = AskedLabels()
    started(controller) {
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalSearchedPage provides SearchedPage(shown = asked)) {
                    ApplicationThemeProvider(theme = Theme.dark()) { page(controller) }
                }
            }
            waitForIdle()
        }
    }
    return asked.toSet()
}

class SettingsHeadingsTest : FunSpec({
    context("the headings the search knows") {
        test("are those of the page of the look") {
            val controller = appearanceControllerOf(AppearanceRepository(AppearanceMock()))
            headingsOn(controller) { shown -> AppearancePage(shown) } shouldBe reportedBy(AppearanceRoute)
        }

        test("are those of the page of the themes") {
            val controller = themesControllerOf(ThemeRepository(ThemeMock()), AppearanceRepository(AppearanceMock()))
            headingsOn(controller) { shown -> ThemesPage(shown) } shouldBe reportedBy(ThemesRoute)
        }

        test("are those of the page of the language") {
            val record = LanguageRecord(chosen = null, languages = EngineLanguages.all)
            val controller = languageControllerOf(LanguageRepository(LanguageMock(record)))
            headingsOn(controller) { shown -> LanguagePage(shown) } shouldBe reportedBy(LanguageRoute)
        }

        test("are those of the page of the log") {
            val file = LogFileRecord(location = "/logs/kide.log", maxAge = null, maxTotalSize = null)
            val source = LogMock(LogRecord(level = LogLevel.Info, file = file))
            val controller = logControllerOf(LogRepository(source))
            headingsOn(controller) { shown -> LogPage(shown) } shouldBe reportedBy(LogRoute)
        }

        test("are the names of the plugins on their page") {
            val controller = pluginsControllerOf(PluginRepository(PluginMock(plugins = listOf(PingRecord))))
            headingsOn(controller) { shown -> PluginsPage(shown) } shouldBe
                reportedBy(PluginsRoute) + Message.of(PingRecord.name)
        }
    }
})
