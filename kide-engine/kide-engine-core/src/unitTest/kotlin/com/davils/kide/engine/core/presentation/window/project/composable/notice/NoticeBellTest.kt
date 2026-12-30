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

package com.davils.kide.engine.core.presentation.window.project.composable.notice

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescriptionExactly
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.engine.core.data.mock.project.ProjectMock
import com.davils.kide.engine.core.data.repository.project.ProjectRepository
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.engine.core.fixture.plugin.NoteRoute
import com.davils.kide.engine.core.fixture.project.ProjectParts
import com.davils.kide.engine.core.fixture.project.awaitCount
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.openedIn
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectLinks
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

private const val TITLE: String = "Built"
private const val BELL: String = "Notices"

private val BUILT: Notice = Notice(title = Message.of(TITLE), text = Message.of("All of it"), route = NoteRoute)
private val BROKEN: Notice = Notice(title = Message.of("Broken"), level = NoticeLevel.Error)
private val SLOW: Notice = Notice(title = Message.of("Slow"), level = NoticeLevel.Warning)

@OptIn(ExperimentalTestApi::class)
private suspend fun showing(
    notices: List<Notice>,
    block: ComposeUiTest.(service: NoticeService, opened: () -> List<Route>) -> Unit,
) {
    val opened = MutableStateFlow(emptyList<Route>())
    val parts = ProjectParts(links = ProjectLinks(onOpen = { route -> opened.update { known -> known + route } }))
    notices.forEach { notice -> parts.notices.show(notice = notice, source = "Note", plugin = "com.davils.note") }
    val projects = ProjectRepository(ProjectMock())
    val controller = parts.controllerOf(key = openedIn(projects), projects = projects)
    started(controller) {
        runComposeUiTest {
            setContent { ApplicationThemeProvider(theme = Theme.dark()) { NoticeBell(controller) } }
            block(parts.notices) { opened.value }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.ring(count: Int) {
    val label = BELL.takeIf { count == 0 } ?: "$BELL ($count)"
    val bell = onNode(hasContentDescriptionExactly(label) and hasClickAction())
    waitUntil { bell.isDisplayed() }
    bell.performClick()
}

@OptIn(ExperimentalTestApi::class)
class NoticeBellTest : FunSpec({
    context("the bell in the title bar") {
        test("counts what is new, and shows what it is about, who says it and how bad it is") {
            showing(listOf(BUILT, BROKEN, SLOW)) { service, _ ->
                ring(count = 3)
                listOf(TITLE, "All of it", "Broken", "Slow").forEach { text -> awaitText(text) }
                listOf("Information", "Error", "Warning").forEach { level ->
                    onNodeWithContentDescription(level).assertExists()
                }
                awaitCount(text = "Note · Just now", count = 3)
                waitUntil { service.records.current().all { notice -> notice.isRead } }
                ring(count = 0)
                awaitCount(text = TITLE, count = 0)
            }
        }

        test("opens the page a notice is about and puts the list away") {
            showing(listOf(BUILT, BROKEN)) { _, opened ->
                ring(count = 2)
                awaitCount(text = "Open", count = 1)
                onNodeWithText("Open").performClick()
                waitUntil { opened() == listOf(NoteRoute) }
                awaitCount(text = TITLE, count = 0)
            }
        }

        test("removes them one by one or all at once, and says so when there is none") {
            showing(listOf(BUILT, BROKEN, SLOW)) { service, _ ->
                ring(count = 3)
                awaitText(TITLE)
                onNodeWithContentDescription("Remove Built").performClick()
                awaitCount(text = TITLE, count = 0)
                service.records.current().size shouldBe 2
                onNodeWithContentDescription("Remove all notices").performClick()
                awaitText("No notices")
                onNodeWithContentDescription("Remove all notices").assertDoesNotExist()
            }
        }
    }
})
