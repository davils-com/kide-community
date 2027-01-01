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

package com.davils.kide.plugin.terminal.question.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davils.kide.plugin.terminal.question.Question
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text

private const val MOST_SHOWN: Int = 4_000

@Composable
internal fun QuestionDialog(question: Question?, onAgree: (Question) -> Unit, onLeave: () -> Unit) {
    val last = remember { arrayOfNulls<Question>(1) }
    if (question != null) last[0] = question
    val shown = last[0] ?: return
    val texts = TerminalTexts.question
    AlertDialog(open = question != null, onOpenChange = { onLeave() }) {
        when (shown) {
            is Question.Close -> {
                Words(title = texts.close.title.text(), text = texts.close.text(shown.programs.joinToString()).text())
            }

            is Question.Paste -> {
                val lines = shown.paste.lines.toLong()
                val hint = texts.paste.cleaned(lines).takeIf { shown.paste.isChanged } ?: texts.paste.text(lines)
                Words(title = texts.paste.title.text(), text = hint.text())
                Preview(shown.paste.cleaned)
            }

            is Question.Take -> {
                Words(title = texts.take.title.text(), text = texts.take.text.text())
                Preview(shown.text)
            }
        }
        AlertDialogFooter {
            AlertDialogCancel(onClick = onLeave) { Text(texts.cancel.text()) }
            AlertDialogAction(onClick = { onAgree(shown) }) { Text(agreeOf(shown)) }
        }
    }
}

@Composable
private fun agreeOf(question: Question): String {
    val texts = TerminalTexts.question
    return when (question) {
        is Question.Close -> texts.close.agree.text()
        is Question.Paste -> texts.paste.agree.text()
        is Question.Take -> texts.take.agree.text()
    }
}

@Composable
private fun Words(title: String, text: String) {
    AlertDialogHeader {
        AlertDialogTitle(title)
        AlertDialogDescription(text)
    }
}

@Composable
private fun Preview(text: String) {
    val theme = Theme.current
    val box = Modifier.fillMaxWidth().heightIn(max = 180.dp).background(theme.colors.surface.sunken)
    Text(
        text = text.take(MOST_SHOWN),
        modifier = box.verticalScroll(rememberScrollState()).padding(8.dp),
        style = TextStyle(fontFamily = theme.typography.families.mono, fontSize = 12.sp),
    )
}
