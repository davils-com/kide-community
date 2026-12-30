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

package com.davils.kide.engine.core.presentation.window.settings.composable.plugin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.dropzone.DropZone
import com.davils.kiro.ui.components.dropzone.dropZoneStyle
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.drag.accepting
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.launch

@Composable
internal fun PluginDrop(controller: PluginsController, isEnabled: Boolean) {
    val texts = EngineTexts.settings.plugins
    val picker = LocalFilePicker.current
    val scope = rememberCoroutineScope()
    val hint = texts.drop.text()
    val request = FileRequest(title = texts.choose.text(), extensions = setOf(PluginsController.ARCHIVE))
    DropZone(
        accepts = accepting(TransferKind.Files),
        onTransfer = { content -> controller.offer(content.files) },
        enabled = isEnabled,
        onBrowse = {
            val _ = scope.launch {
                val picked = picker.pick(request)
                val _ = controller.offer(picked.getOrNull().orEmpty())
            }
        },
        style = dropZoneStyle().copy(description = hint, browseDescription = hint),
    )
}
