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

import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.folder.CreateFolderInput
import com.davils.kide.plugin.mail.domain.usecase.folder.RenameFolderInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class Folders(
    private val actions: FolderActions,
    private val launch: (suspend () -> Unit) -> Unit,
    private val onChange: (account: String) -> Unit,
) {
    private val states: MutableStateFlow<FoldersState> = MutableStateFlow(FoldersState())

    val state: StateFlow<FoldersState> = states.asStateFlow()

    fun ask(task: FolderTask?) {
        states.update { state -> state.copy(task = task, problem = null) }
    }

    fun name(label: String) {
        states.update { state ->
            val task = when (val current = state.task) {
                is FolderTask.Create -> current.copy(label = label)
                is FolderTask.Rename -> current.copy(label = label)
                is FolderTask.Delete, null -> current
            }
            state.copy(task = task, problem = null)
        }
    }

    fun submit() {
        val task = state.value.task ?: return
        launch {
            val problem = done(task)
            states.update { state -> state.copy(task = task.takeIf { problem != null }, problem = problem) }
            if (problem == null) onChange(task.account)
        }
    }

    fun read(folder: Folder) {
        launch {
            val problem = actions.read(folder)
            states.update { state -> state.copy(problem = problem) }
            if (problem == null) onChange(folder.account)
        }
    }

    fun toggle(account: String) {
        states.update { state ->
            val closed = state.collapsed
            state.copy(collapsed = (closed - account).takeIf { account in closed } ?: closed + account)
        }
    }

    private suspend fun done(task: FolderTask): Problem? = when (task) {
        is FolderTask.Create -> {
            actions.create(CreateFolderInput(account = task.account, parent = task.parent, label = task.label))
        }

        is FolderTask.Rename -> {
            actions.rename(RenameFolderInput(folder = task.folder, label = task.label))
        }

        is FolderTask.Delete -> {
            actions.delete(task.folder)
        }
    }
}
