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

package com.davils.kide.plugin.mail.presentation.folder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kide.plugin.mail.presentation.composable.AskDialog
import com.davils.kide.plugin.mail.presentation.composable.LabeledField
import com.davils.kide.plugin.mail.presentation.composable.ProblemAlert
import com.davils.kide.plugin.mail.presentation.composable.Question
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun FolderDialog(folders: Folders) {
    val state by folders.state.collectAsState()
    val task = state.task ?: return
    AskDialog(
        question = questionOf(task),
        isOpen = true,
        onCancel = { folders.ask(null) },
        onConfirm = folders::submit,
    ) {
        ProblemAlert(state.problem)
        if (task !is FolderTask.Delete) {
            LabeledField(MailTexts.folders.name) { Input(value = task.label, onValueChange = folders::name) }
        }
    }
}

@Composable
private fun questionOf(task: FolderTask): Question = when (task) {
    is FolderTask.Create -> {
        Question(
            title = MailTexts.folders.create.takeIf { task.parent == null } ?: MailTexts.folders.createInside,
            detail = task.parent?.label.orEmpty(),
            confirm = MailTexts.folders.confirm,
        )
    }

    is FolderTask.Rename -> {
        Question(title = MailTexts.folders.rename, detail = task.folder.label, confirm = MailTexts.folders.rename)
    }

    is FolderTask.Delete -> {
        val detail = MailTexts.folders.deletion.detail(task.label)
        Question(
            title = MailTexts.folders.deletion.title,
            detail = detail.text(),
            confirm = MailTexts.folders.delete,
            isDestructive = true,
        )
    }
}
