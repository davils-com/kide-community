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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.TextAction
import com.davils.kide.plugin.mail.presentation.composable.headText
import com.davils.kide.plugin.mail.presentation.mailbox.command.CommandSet
import com.davils.kide.plugin.mail.presentation.mailbox.command.MailCommand
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun MailReader(state: MailState, controller: MailController, isCovered: Boolean = false) {
    val content = state.content ?: return Nothing(state)
    val isDraft = state.folder?.role == FolderRole.Drafts
    val answers = CommandSet(state, controller).answering
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = content.subject.ifBlank { MailTexts.noSubject.text() },
            style = headText(isLarge = true),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        MailHead(content = content, answers = answers.takeUnless { isDraft }.orEmpty(), contacts = controller.contacts)
        AttachmentCards(content.attachments)
        MailBody(content = content, isCovered = isCovered || state.isErasing, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isDraft) TextAction(label = MailTexts.continueDraft, onClick = controller.picks::resume)
            if (!isDraft) answers.forEach { command -> AnswerButton(command) }
        }
    }
}

@Composable
private fun AnswerButton(command: MailCommand) {
    IconAction(
        label = command.label,
        icon = command.icon,
        onClick = command.run,
        isEnabled = command.isEnabled,
        isLabelled = true,
        variant = ButtonVariant.Outline,
    )
}

@Composable
private fun Nothing(state: MailState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val count = state.pick.keys.size
        val text = MailTexts.nothingOpen.takeIf { count == 0 } ?: MailTexts.picked(count.toLong())
        if (state.isReading) Spinner()
        if (!state.isReading) Text(text = text.text(), color = Theme.current.colors.content.subtle)
    }
}
