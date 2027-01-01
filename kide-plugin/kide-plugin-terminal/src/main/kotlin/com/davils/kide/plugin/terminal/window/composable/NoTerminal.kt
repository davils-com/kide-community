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

package com.davils.kide.plugin.terminal.window.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyContent
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Terminal

@Composable
internal fun NoTerminal(onOpen: (() -> Unit)?) {
    val texts = TerminalTexts.empty
    Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
    ) {
        Empty {
            EmptyHeader {
                EmptyMedia(variant = EmptyMediaVariant.Icon) {
                    Icon(icon = Lucide.Terminal, contentDescription = null)
                }
                EmptyTitle(texts.title.text())
                EmptyDescription(texts.text.text())
            }
            if (onOpen != null) {
                EmptyContent {
                    Button(onClick = onOpen, variant = ButtonVariant.Outline) { Text(TerminalTexts.action.open.text()) }
                }
            }
        }
    }
}
