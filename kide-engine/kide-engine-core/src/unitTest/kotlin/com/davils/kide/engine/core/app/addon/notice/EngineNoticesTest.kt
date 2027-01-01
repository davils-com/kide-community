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

package com.davils.kide.engine.core.app.addon.notice

import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kide.engine.core.data.mock.AppearanceMock
import com.davils.kide.engine.core.data.mock.FileMock
import com.davils.kide.engine.core.data.mock.ThemeMock
import com.davils.kide.engine.core.data.mock.plugin.PluginMock
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.data.repository.FileRepository
import com.davils.kide.engine.core.data.repository.ThemeRepository
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.service.notice.NoticeLog
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.engine.core.domain.usecase.theme.WatchThemes
import com.davils.kide.engine.core.fixture.PingRecord
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kore.kheck.Logger
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private suspend fun following(
    projects: ProjectMock = ProjectMock(),
    plugins: PluginMock = PluginMock(),
    files: FileMock = FileMock(),
    appearance: AppearanceMock = AppearanceMock(),
    block: suspend (NoticeService) -> Unit,
) {
    val service = NoticeService(NoticeLog(Logger.None))
    val notices = EngineNotices(
        service = service,
        projects = ProjectRepository(projects),
        plugins = PluginRepository(plugins),
        files = FileRepository(files),
        watchThemes = WatchThemes(themes = ThemeRepository(ThemeMock()), appearance = AppearanceRepository(appearance)),
        patience = Duration.ZERO,
    )
    coroutineScope {
        val following = launch { notices.follow() }
        block(service)
        following.cancel()
    }
}

private suspend fun NoticeService.await(count: Int): List<Pair<String, NoticeLevel>> {
    val formats = Formats(Language.Root)
    val found = withTimeout(5.seconds) { records.changes.first { shown -> shown.size == count } }
    return found.map { notice -> notice.title.text(formats) to notice.level }
}

class EngineNoticesTest : FunSpec({
    context("what Kide tells by itself") {
        test("is a plugin that is refused or crashed, once each") {
            val refused = PingRecord.copy(isRunning = false, fault = PluginFault(FaultKind.Expired))
            val plugins = PluginMock(plugins = listOf(refused))
            following(plugins = plugins) { service ->
                service.await(count = 1) shouldBe listOf("Ping" to NoticeLevel.Warning)
                plugins.enable(id = "com.acme.ping", isEnabled = true) shouldBe null
                plugins.crashed(id = "com.acme.ping", failure = "IllegalStateException")
                service.await(count = 2).first() shouldBe ("Ping" to NoticeLevel.Error)
            }
        }

        test("is a chosen theme that is missing") {
            val appearance = AppearanceMock()
            following(appearance = appearance) { service ->
                appearance.writeTheme(isDark = true, id = "night") shouldBe true
                service.await(count = 1) shouldBe listOf("The theme night is missing" to NoticeLevel.Warning)
            }
        }

        test("is a directory that is missing, again when it goes a second time") {
            val projects = ProjectMock()
            val _ = projects.open("/work/nori")
            following(projects = projects) { service ->
                projects.lose(isMissing = true)
                service.await(count = 1) shouldBe listOf("Directory not found" to NoticeLevel.Warning)
                val [notice] = service.records.current()
                notice.source shouldBe "nori"
            }
        }

        test("is an arrangement that could not be read, used, saved or changed") {
            val projects = ProjectMock()
            val _ = projects.open("/work/nori")
            following(projects = projects) { service ->
                val titles = LayoutFault.entries.mapIndexed { index, fault ->
                    projects.spoil(fault)
                    val [title, _] = service.await(count = index + 1).first()
                    title
                }
                val anew = "The arrangement starts anew"
                titles shouldBe listOf(
                    anew,
                    anew,
                    "The arrangement was not saved",
                    "The arrangement comes from a newer Kide",
                )
            }
        }

        test("is a file that is newer, wrong, damaged or out of reach, each once") {
            val files = FileMock()
            following(files = files) { service ->
                val titles = FileFault.entries.mapIndexed { index, fault ->
                    files.told.update { known -> known + FileFaultRecord(file = "state://a/menu.yaml", fault = fault) }
                    val [title, level] = service.await(count = index + 1).first()
                    level shouldBe NoticeLevel.Warning
                    title
                }
                titles shouldBe listOf(
                    "menu.yaml comes from a newer Kide",
                    "menu.yaml has a mistake",
                    "menu.yaml was damaged",
                    "menu.yaml cannot be read",
                )
            }
        }
    }
})
