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

package com.davils.kide.engine.core.presentation.window.start.page

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.fixture.project.ProjectsStart
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.recentProject
import com.davils.kide.engine.core.fixture.project.showing
import com.davils.kide.engine.core.fixture.started
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.format.RelativeUnit
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

private const val DIALOG: String = "Open a project"
private const val WORK: String = "/work/nori"
private const val OPEN: String = "Open"
private const val KASSE: String = "Kasse"

private suspend fun shown(
    start: ProjectsStart,
    picker: FilePickerMock = FilePickerMock(),
    test: ComposeUiTest.() -> Unit,
) {
    started(start.controller) { showing(picker = picker, page = { ProjectsPage(start.controller) }, test = test) }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.isAbove(first: String, second: String): Boolean {
    val [top, bottom] = listOf(first, second).map { name -> onNodeWithText(name).getUnclippedBoundsInRoot().top }
    return top < bottom
}

@OptIn(ExperimentalTestApi::class)
class ProjectsPageTest : FunSpec({
    context("the page with the projects") {
        test("says what to do while there is no project, and leads to a new one") {
            val start = ProjectsStart()
            shown(start) {
                onNodeWithText("No projects yet").assertIsDisplayed()
                onNodeWithText("New project").performClick()
                waitUntil { start.created.get() == 1 }
            }
        }

        test("shows where a project is and when it was open, and opens it") {
            val hours = Clock.System.now() - 2.hours - 5.minutes
            val start = ProjectsStart(listOf(recentProject("Nori"), recentProject(name = KASSE, opened = hours)))
            shown(start) {
                awaitText("~/Nori")
                countOf("Just now") shouldBe 1
                countOf(Formats(Language.Root).relative(amount = -2, unit = RelativeUnit.Hour)) shouldBe 1
                onNodeWithText(KASSE).performClick()
                waitUntil { start.opened() == listOf("/home/ada/Kasse") }
            }
        }

        test("opens a project with the keyboard") {
            val start = ProjectsStart(listOf(recentProject("Nori")))
            shown(start) {
                awaitText("Nori")
                onNode(hasContentDescription("Row 1 of 1") and hasClickAction()).requestFocus()
                onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
                waitUntil { start.opened() == listOf("/home/ada/Nori") }
            }
        }

        test("sorts by the column the user chooses, and the other way when it is chosen again") {
            val yesterday = Clock.System.now() - 24.hours
            val start = ProjectsStart(listOf(recentProject("Nori"), recentProject(name = KASSE, opened = yesterday)))
            shown(start) {
                awaitText(KASSE)
                isAbove(first = "Nori", second = KASSE) shouldBe true
                onNodeWithText("Name").performClick()
                waitUntil { isAbove(first = KASSE, second = "Nori") }
                onNode(hasStateDescription("ascending")).assertTextEquals("Name")
                onNodeWithText("Name").performClick()
                waitUntil { isAbove(first = "Nori", second = KASSE) }
                onNodeWithText("Opened").performClick()
                waitUntil { countOf("Nori") == 1 && isAbove(first = "Nori", second = KASSE) }
                onNode(hasStateDescription("descending")).assertTextEquals("Opened")
            }
        }

        test("finds a project by its name and its place") {
            val start = ProjectsStart(listOf(recentProject("Nori"), recentProject(KASSE)))
            shown(start) {
                onNode(hasSetTextAction()).performTextInput("kas")
                waitUntil { countOf("Nori") == 0 }
                countOf(KASSE) shouldBe 1
                onNode(hasSetTextAction()).performTextReplacement("~/")
                waitUntil { countOf("Nori") == 1 }
                onNode(hasSetTextAction()).performTextReplacement("xyz")
                awaitText("No project found")
            }
        }

        test("keeps a project whose directory is gone, does not open it, and removes it when asked to") {
            val start = ProjectsStart(projects = listOf(recentProject("Nori")), missing = setOf("/home/ada/Nori"))
            shown(start) {
                awaitText("Directory not found")
                onNodeWithText("Nori").performClick()
                waitForIdle()
                start.opened() shouldBe emptyList()
                onNodeWithContentDescription("Remove Nori from the list").performClick()
                awaitText("No projects yet")
            }
        }

        test("says why a project cannot be opened") {
            val start = ProjectsStart(listOf(recentProject("Nori")))
            start.source.fault = ProjectFault.TooNew
            shown(start) {
                onNodeWithText("Nori").performClick()
                awaitText("A newer version of Kide created this project. Update Kide to open it.")
            }
        }

        test("opens the directory the user chooses") {
            val start = ProjectsStart()
            val directory = tempdir()
            val picker = FilePickerMock(directory = transferFile(directory.toPath()))
            shown(start = start, picker = picker) {
                onNodeWithText(OPEN).performClick()
                waitUntil { start.opened() == listOf(directory.path) }
                picker.directoryRequests.single().start shouldBe "~/Projects"
            }
        }

        test("asks for the path where the system has no dialog for it") {
            val start = ProjectsStart()
            shown(start = start, picker = FilePickerMock(failure = FilePickerFailure.Unavailable)) {
                onNodeWithText(OPEN).performClick()
                awaitText(DIALOG)
                onNode(hasSetTextAction() and hasText("~/Projects")).performTextReplacement(WORK)
                val confirm = onAllNodes(hasText(OPEN) and hasClickAction()).onLast()
                confirm.performClick()
                waitUntil { start.opened() == listOf(WORK) }
                onNodeWithText(OPEN).performClick()
                awaitText(DIALOG)
                val field = hasSetTextAction() and isFocused()
                waitUntil { onAllNodes(field).fetchSemanticsNodes().size == 1 }
                onNode(field).performTextReplacement("/work/kasse")
                onNode(field).performKeyInput { pressKey(Key.Enter) }
                waitUntil { start.opened() == listOf(WORK, "/work/kasse") }
                countOf(DIALOG) shouldBe 0
            }
        }
    }
})
