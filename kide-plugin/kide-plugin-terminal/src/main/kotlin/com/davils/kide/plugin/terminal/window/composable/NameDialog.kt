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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dialog.DialogDescription
import com.davils.kiro.ui.components.dialog.DialogFooter
import com.davils.kiro.ui.components.dialog.DialogHeader
import com.davils.kiro.ui.components.dialog.DialogTitle
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

private const val LONGEST: Int = 80

@Composable
internal fun NameDialog(isOpen: Boolean, title: String, name: String, onEnd: (name: String?) -> Unit) {
    val texts = TerminalTexts.name
    val field = remember { FocusRequester() }
    var text by remember(isOpen) { mutableStateOf(name) }
    Dialog(open = isOpen, onOpenChange = { onEnd(null) }) {
        LaunchedEffect(Unit) { field.requestFocus() }
        DialogHeader {
            DialogTitle(title)
            DialogDescription(texts.hint.text())
        }
        Input(
            value = text,
            onValueChange = { next -> text = next.take(LONGEST) },
            modifier = Modifier.fillMaxWidth().focusRequester(field).onPreviewKeyEvent { event ->
                val isEnter = event.key == Key.Enter && event.type == KeyEventType.KeyDown
                if (isEnter) onEnd(text)
                isEnter
            },
        )
        DialogFooter {
            Button(onClick = { onEnd(null) }, variant = ButtonVariant.Outline) {
                Text(TerminalTexts.question.cancel.text())
            }
            Button(onClick = { onEnd(text) }) { Text(texts.agree.text()) }
        }
    }
}
