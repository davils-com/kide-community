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

import com.davils.kide.engine.core.data.dto.AppearanceRecord
import com.davils.kide.engine.core.data.dto.LanguageRecord
import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.LanguageMock
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.mock.ThemeMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.LanguageRepository
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.fixture.Night
import com.davils.kide.engine.core.fixture.NightRecord
import com.davils.kide.engine.core.fixture.StudioRecord
import com.davils.kide.engine.core.fixture.controller.appearanceControllerOf
import com.davils.kide.engine.core.fixture.controller.languageControllerOf
import com.davils.kide.engine.core.fixture.controller.logControllerOf
import com.davils.kide.engine.core.fixture.controller.themesControllerOf
import com.davils.kide.engine.core.fixture.plugin.granted
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.texts.EngineLanguages
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.theme.PageTheme
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kore.core.size.mebibytes
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.days

private const val DAYS: Int = 7
private const val LIMIT: Int = 10
private const val POINTS: Int = 21
private const val WIDER: Int = 150
private const val HUGE: Int = 999
private const val LARGER: Float = 1.5f

private val PLAIN: AppearanceRecord = AppearanceRecord(textScale = 1f, interfaceScale = 1f)
private val FILE: LogFileRecord = LogFileRecord(location = "/log", maxAge = 1.days, maxTotalSize = null)

private suspend fun looksOf(source: AppearanceMock, access: PageAccess, block: suspend (PluginAppearancePage) -> Unit) {
    val controller = appearanceControllerOf(AppearanceRepository(source))
    started(controller) {
        val link = PageLink(sharedOf(controller.state.value))
        block(PluginAppearancePage(link = link, access = access, controller = controller))
    }
}

private suspend fun themesOf(
    themes: ThemeMock,
    looks: AppearanceMock,
    access: PageAccess,
    block: suspend (PluginThemesPage) -> Unit,
) {
    val controller = themesControllerOf(ThemeRepository(themes), AppearanceRepository(looks))
    started(controller) {
        val link = PageLink(sharedOf(controller.state.value))
        block(PluginThemesPage(link = link, access = access, controller = controller))
    }
}

private suspend fun logOf(source: LogMock, access: PageAccess, block: suspend (PluginLogPage) -> Unit) {
    val controller = logControllerOf(LogRepository(source))
    started(controller) {
        val link = PageLink(sharedOf(controller.state.value))
        block(PluginLogPage(link = link, access = access, controller = controller))
    }
}

class PluginSettingsPagesTest : FunSpec({
    context("the pages of the settings") {
        test("take from a plugin what they take from the user") {
            granted(tempdir()) { access ->
                val looks = AppearanceMock(PLAIN)
                looksOf(source = looks, access = access) { page ->
                    page.rescale(HUGE)
                    page.recolor(ColorMode.Dark)
                    page.resize(POINTS)
                    page.rescale(WIDER)
                    val wanted = AppearanceRecord(textScale = LARGER, interfaceScale = LARGER, mode = ColorMode.Dark)
                    looks.records.changes.first { record -> record == wanted } shouldBe wanted
                }
                val log = LogMock(LogRecord(level = LogLevel.Info, file = FILE))
                logOf(source = log, access = access) { page ->
                    page.record(LogLevel.Warn)
                    page.keepFor(DAYS)
                    page.keepAtMost(LIMIT)
                    val file = FILE.copy(maxAge = DAYS.days, maxTotalSize = LIMIT.mebibytes)
                    val wanted = LogRecord(level = LogLevel.Warn, file = file)
                    log.records.changes.first { record -> record == wanted } shouldBe wanted
                }
            }
        }

        test("keep what the administrator decided") {
            granted(tempdir()) { access ->
                val locked = PLAIN.copy(
                    isTextScaleEnforced = true,
                    isInterfaceScaleEnforced = true,
                    isModeEnforced = true,
                )
                val looks = AppearanceMock(locked)
                looksOf(source = looks, access = access) { page ->
                    page.recolor(ColorMode.Dark)
                    page.resize(POINTS)
                    page.rescale(WIDER)
                }
                looks.records.current() shouldBe locked
                val file = FILE.copy(isMaxAgeEnforced = true, isMaxTotalSizeEnforced = true)
                listOf(file, null).forEach { kept ->
                    val record = LogRecord(level = LogLevel.Info, file = kept, isLevelEnforced = true)
                    val log = LogMock(record)
                    logOf(source = log, access = access) { page ->
                        page.record(LogLevel.Trace)
                        page.keepFor(DAYS)
                        page.keepAtMost(LIMIT)
                    }
                    log.records.current() shouldBe record
                }
            }
        }

        test("hold the themes a plugin chooses, creates, changes and deletes") {
            granted(tempdir()) { access ->
                val looks = AppearanceMock(PLAIN)
                val themes = ThemeMock(records = listOf(NightRecord, StudioRecord))
                themesOf(themes = themes, looks = looks, access = access) { page ->
                    page.choose("gone")
                    page.choose(NightRecord.id)
                    val _ = looks.records.changes.first { record -> record.darkTheme == NightRecord.id }
                    page.change(id = StudioRecord.id, scheme = Night)
                    page.remove(StudioRecord.id)
                    page.create(Night.copy(name = "Day"))
                    val _ = themes.records.changes.first { records -> records.any { theme -> theme.id == "day" } }
                    val late = Night.copy(name = "Late")
                    page.change(id = NightRecord.id, scheme = late)
                    val _ = themes.records.changes.first { records -> records.any { theme -> theme.scheme == late } }
                    page.remove(NightRecord.id)
                    val _ = looks.records.changes.first { record -> record.darkTheme == null }
                    themes.records.current() shouldContain StudioRecord
                    val shown = page.state.value
                    shown.themes.map(PageTheme::id) shouldContain NightRecord.id
                }
            }
        }

        test("keep the theme the administrator decided and create none where that is forbidden") {
            granted(tempdir()) { access ->
                val locked = PLAIN.copy(isDarkThemeEnforced = true, areOwnThemesAllowed = false)
                val looks = AppearanceMock(locked)
                val themes = ThemeMock(records = listOf(NightRecord))
                themesOf(themes = themes, looks = looks, access = access) { page ->
                    page.state.value.areOwnThemesAllowed shouldBe false
                    page.choose(NightRecord.id)
                    page.create(Night)
                }
                looks.records.current() shouldBe locked
                themes.records.current().count { theme -> theme.scheme == Night } shouldBe 1
            }
        }

        test("speak only the languages of Kide") {
            granted(tempdir()) { access ->
                val source = LanguageMock(LanguageRecord(chosen = null, languages = EngineLanguages.all))
                val controller = languageControllerOf(LanguageRepository(source))
                started(controller) {
                    val link = PageLink(sharedOf(controller.state.value))
                    val page = PluginLanguagePage(link = link, access = access, controller = controller)
                    page.speak("tlh")
                    page.speak("de")
                    val chosen = source.records.changes.first { record -> record.chosen != null }
                    chosen.chosen shouldBe "de"
                }
            }
        }
    }
})
