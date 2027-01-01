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

package com.davils.kide.plugin.mail.presentation.mailbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.Attachment
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Download
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Paperclip
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kiro.ui.transfer.picker.SaveRequest
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AttachmentCards(attachments: List<Attachment>) {
    if (attachments.isEmpty()) return
    val picker = LocalFilePicker.current
    val scope = rememberCoroutineScope()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        attachments.forEach { attachment ->
            Button(
                onClick = {
                    val _ = scope.launch {
                        val _ = picker.save(SaveRequest(fileNameOf(attachment.name)), attachment.content.toByteArray())
                    }
                },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
            ) {
                Icon(Lucide.Paperclip, contentDescription = null)
                Text(text = attachment.name, maxLines = 1)
                Text(text = attachment.shownSize, color = Theme.current.colors.content.subtle, maxLines = 1)
                Icon(Lucide.Download, contentDescription = MailTexts.saveAttachment(attachment.name).text())
            }
        }
    }
}

internal fun fileNameOf(name: String): String {
    val plain = name.substringAfterLast('/').substringAfterLast('\\')
    val cleaned = plain.filterNot(Char::isISOControl).trim()
    val kept = cleaned.takeLast(SaveRequest.MAX_NAME_LENGTH)
    return kept.takeUnless { found -> found.all { char -> char == '.' } } ?: "attachment"
}
