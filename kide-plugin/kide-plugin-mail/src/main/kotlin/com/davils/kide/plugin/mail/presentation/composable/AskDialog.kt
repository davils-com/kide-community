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

package com.davils.kide.plugin.mail.presentation.composable

import androidx.compose.runtime.Composable
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun AskDialog(
    question: Question,
    isOpen: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    val variant = ButtonVariant.Destructive.takeIf { question.isDestructive } ?: ButtonVariant.Default
    AlertDialog(open = isOpen, onOpenChange = { onCancel() }) {
        AlertDialogHeader {
            AlertDialogTitle(question.title.text())
            AlertDialogDescription(question.detail)
        }
        content()
        AlertDialogFooter {
            AlertDialogCancel(onClick = onCancel) { Text(MailTexts.cancel.text()) }
            AlertDialogAction(onClick = onConfirm, variant = variant) { Text(question.confirm.text()) }
        }
    }
}
