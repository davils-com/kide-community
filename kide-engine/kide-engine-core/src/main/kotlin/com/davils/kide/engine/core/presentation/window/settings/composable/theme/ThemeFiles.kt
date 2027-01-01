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

package com.davils.kide.engine.core.presentation.window.settings.composable.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeProblem
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.transfer.picker.FilePicker
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kiro.ui.transfer.picker.SaveRequest
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private val FORMATS: Set<String> = setOf(ThemesController.FORMAT, "yml")

internal class ThemeFiles(
    private val picker: FilePicker,
    private val scope: CoroutineScope,
    private val controller: ThemesController,
    private val openTitle: String,
    private val saveTitle: String,
) {
    fun open() {
        val _ = scope.launch {
            val picked = picker.pick(FileRequest(title = openTitle, extensions = FORMATS))
            controller.take(picked.getOrNull().orEmpty())
        }
    }

    fun save(theme: Theme) {
        val _ = scope.launch { controller.report(ThemeProblem.NotExported.takeUnless { isSaved(theme) }) }
    }

    private suspend fun isSaved(theme: Theme): Boolean {
        val text = controller.textOf(theme) ?: return false
        val request = SaveRequest(
            name = "${theme.id}.${ThemesController.FORMAT}",
            title = saveTitle,
            extensions = setOf(ThemesController.FORMAT),
        )
        val saved = picker.save(request = request, content = text.encodeToByteArray())
        return !saved.isFailure
    }
}

@Composable
internal fun rememberThemeFiles(controller: ThemesController): ThemeFiles {
    val texts = EngineTexts.settings.themes
    val picker = LocalFilePicker.current
    val scope = rememberCoroutineScope()
    val openTitle = texts.choose.text()
    val saveTitle = texts.keep.text()
    return remember(picker, scope, controller, openTitle, saveTitle) {
        ThemeFiles(
            picker = picker,
            scope = scope,
            controller = controller,
            openTitle = openTitle,
            saveTitle = saveTitle,
        )
    }
}
