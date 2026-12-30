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
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.data.dto.project.TemplateRecord
import com.davils.kide.engine.core.fixture.project.ProjectCreation
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.showing
import com.davils.kide.engine.core.fixture.started
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

private const val CREATE: String = "Create"
private const val NOTES: String = "Notes"

private val notes: TemplateRecord = TemplateRecord(
    id = "com.davils.note.notes",
    title = Message.of(NOTES),
    description = Message.of("A directory for notes."),
    icon = IconKey("notebook"),
)

private suspend fun shown(
    creation: ProjectCreation,
    picker: FilePickerMock = FilePickerMock(),
    test: ComposeUiTest.() -> Unit,
) {
    started(creation.controller) {
        showing(picker = picker, page = { NewProjectPage(creation.controller) }, test = test)
    }
}

@OptIn(ExperimentalTestApi::class)
class NewProjectPageTest : FunSpec({
    context("the page of a new project") {
        test("starts in the name, says where the project will be, and creates it with Enter") {
            val creation = ProjectCreation()
            shown(creation) {
                waitUntil { onAllNodes(hasSetTextAction() and isFocused()).fetchSemanticsNodes().size == 1 }
                countOf("Enter a name.") shouldBe 0
                onNode(isFocused()).performTextInput("Nori")
                awaitText("Will be created in ~/Projects/Nori")
                onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
                waitUntil { creation.isOpen() }
                creation.created().single().template shouldBe null
            }
        }

        test("asks for a name only after the user tried to go on without one") {
            shown(ProjectCreation()) {
                onNodeWithText(CREATE).performClick()
                awaitText("Enter a name.")
            }
        }

        test("says at the field what is wrong with it, and in a message what is wrong otherwise") {
            val creation = ProjectCreation()
            creation.source.fault = ProjectFault.NotWritable
            shown(creation) {
                onNode(isFocused()).performTextInput("Nori")
                awaitText("Kide cannot write to this directory.")
                countOf("That did not work") shouldBe 0
                creation.source.fault = ProjectFault.Failed
                onNodeWithText(CREATE).performClick()
                awaitText("Kide could not open or create the project. The log says more.")
            }
        }

        test("offers the kinds of the plugins, and falls back when the chosen one leaves") {
            val creation = ProjectCreation(listOf(notes))
            shown(creation) {
                onNodeWithText(NOTES).performClick()
                onNode(isSelectable() and hasText(NOTES)).assertIsSelected()
                onAllNodes(hasSetTextAction())[0].performTextInput("Nori")
                creation.source.offered.value = emptyList()
                waitUntil { countOf(NOTES) == 0 }
                onNode(isSelectable() and hasText("Empty project")).assertIsSelected()
                onNodeWithText(CREATE).performClick()
                waitUntil { creation.isOpen() }
                creation.created().single().template shouldBe null
            }
        }

        test("takes the directory the user chooses, and leads back") {
            val creation = ProjectCreation()
            val directory = tempdir()
            shown(creation = creation, picker = FilePickerMock(directory = transferFile(directory.toPath()))) {
                onNodeWithContentDescription("Choose a directory").performClick()
                awaitText(directory.path)
                onNodeWithText("Cancel").performClick()
                waitUntil { creation.left.get() == 1 }
            }
        }
    }
})
