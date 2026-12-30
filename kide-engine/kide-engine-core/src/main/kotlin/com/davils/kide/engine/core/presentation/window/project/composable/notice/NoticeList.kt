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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.composable.rememberNow
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.popover.PopoverTitle
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.ListX
import com.davils.kiro.ui.icons.lucide.Lucide

private val HEIGHT: Dp = 480.dp

@Composable
internal fun ColumnScope.NoticeList(controller: ProjectController, onOpen: () -> Unit) {
    val state by controller.state.collectAsState()
    val texts = EngineTexts.notices
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PopoverTitle(texts.title.text())
        if (state.notices.isNotEmpty()) ClearButton(controller)
    }
    if (state.notices.isEmpty()) return NoNotices()
    val now = rememberNow()
    ScrollArea(modifier = Modifier.heightIn(max = HEIGHT), label = texts.title.text()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            state.notices.forEach { notice ->
                key(notice.id) {
                    Separator()
                    NoticeItem(notice = notice, now = now, controller = controller, onOpen = onOpen)
                }
            }
        }
    }
}

@Composable
private fun ClearButton(controller: ProjectController) {
    Button(onClick = controller::clearNotices, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm) {
        Icon(icon = Lucide.ListX, contentDescription = EngineTexts.notices.clear.text())
    }
}

@Composable
private fun NoNotices() {
    val texts = EngineTexts.notices.none
    Empty(modifier = Modifier.fillMaxWidth()) {
        EmptyHeader {
            EmptyMedia(variant = EmptyMediaVariant.Icon) { Icon(icon = Lucide.Bell, contentDescription = null) }
            EmptyTitle(texts.title.text())
            EmptyDescription(texts.text.text())
        }
    }
}
