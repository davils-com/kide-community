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

import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kide.engine.core.domain.usecase.theme.ChangeTheme
import com.davils.kide.engine.core.domain.usecase.theme.ChooseTheme
import com.davils.kide.engine.core.domain.usecase.theme.CreateTheme
import com.davils.kide.engine.core.domain.usecase.theme.ExportTheme
import com.davils.kide.engine.core.domain.usecase.theme.ImportTheme
import com.davils.kide.engine.core.domain.usecase.theme.ImportThemeInput
import com.davils.kide.engine.core.domain.usecase.theme.RemoveTheme
import com.davils.kide.engine.core.domain.usecase.theme.WatchThemes
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize
import com.davils.kore.core.size.kibibytes

internal class ThemesController(
    private val watchThemes: WatchThemes,
    private val chooseTheme: ChooseTheme,
    private val createTheme: CreateTheme,
    private val changeTheme: ChangeTheme,
    private val removeTheme: RemoveTheme,
    private val importTheme: ImportTheme,
    private val exportTheme: ExportTheme,
) : StatefulController<ThemesState>(initial = ThemesState(watchThemes().current())) {
    override suspend fun onStart() {
        observe(watchThemes().changes) { state, overview -> state.copy(overview = overview) }
    }

    fun choose(theme: Theme) {
        save { chooseTheme(theme) }
    }

    fun create(scheme: ColorScheme) {
        launch { show(createTheme(scheme)) }
    }

    fun edit(theme: Theme) {
        update { state -> state.copy(editing = theme.id, problem = null) }
    }

    fun close() {
        update { state -> state.copy(editing = null, problem = null) }
    }

    fun change(theme: Theme) {
        save { changeTheme(theme) }
    }

    fun remove(theme: Theme) {
        save { removeTheme(theme) }
    }

    fun take(files: List<TransferFile>) {
        val file = files.firstOrNull() ?: return
        launch { read(file) }
    }

    suspend fun textOf(theme: Theme): String? = exportTheme(theme)

    fun report(problem: ThemeProblem?) {
        update { state -> state.copy(problem = problem) }
    }

    private suspend fun read(file: TransferFile) {
        when (val read = file.readBytes(MAX_SIZE)) {
            is Outcome.Success -> import(name = file.name, text = read.value.decodeToString())
            is Outcome.Failure -> report(problemOf(read.failure))
        }
    }

    private suspend fun import(name: String, text: String) {
        val input = ImportThemeInput(name = name.substringBeforeLast('.'), text = text)
        when (val imported = importTheme(input)) {
            is Outcome.Success -> show(imported.value)
            is Outcome.Failure -> report(imported.failure)
        }
    }

    private fun show(id: String?) {
        val problem = ThemeProblem.NotSaved.takeIf { id == null }
        update { state -> state.copy(editing = id, problem = problem) }
    }

    private fun problemOf(refusal: TransferRefusal): ThemeProblem = when (refusal) {
        TransferRefusal.TooLarge -> ThemeProblem.TooLarge
        TransferRefusal.Unreadable -> ThemeProblem.Unreadable
    }

    private fun save(change: suspend () -> Boolean) {
        launch {
            val isSaved = change()
            report(ThemeProblem.NotSaved.takeUnless { isSaved })
        }
    }

    companion object {
        const val FORMAT: String = "yaml"

        private val MAX_SIZE: DataSize = 64.kibibytes
    }
}
