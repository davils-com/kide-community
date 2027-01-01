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

package com.davils.kide.plugin.mail.presentation.composer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.ProblemAlert
import com.davils.kide.plugin.mail.presentation.composable.TextAction
import com.davils.kide.plugin.mail.presentation.composable.smallText
import com.davils.kide.plugin.mail.presentation.composable.tinyText
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.Textarea
import com.davils.kiro.ui.components.input.textareaStyle
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.tagsinput.TagsInputTag
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Paperclip
import com.davils.kiro.ui.icons.lucide.Send
import com.davils.kiro.ui.icons.lucide.Trash
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.drag.DropTargetState
import com.davils.kiro.ui.transfer.drag.accepting
import com.davils.kiro.ui.transfer.drag.dropTarget
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.launch

@Composable
internal fun Letter(composer: Composer, onDiscard: () -> Unit) {
    val state by composer.state.collectAsState()
    val target = remember { DropTargetState() }
    val dropping = Modifier.dropTarget(
        accepts = accepting(TransferKind.Files),
        state = target,
        isEnabled = state.isEditable,
        onDrop = { drop -> composer.attach(drop.content.files) },
    )
    Column(
        modifier = Modifier.fillMaxSize().then(dropping).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LetterBar(state = state, composer = composer, onDiscard = onDiscard)
        ProblemAlert(state.problem)
        if (state.isSent) Text(MailTexts.composer.sent.text())
        if (!state.isSent) {
            Address(state, composer)
            AttachedFiles(state, composer)
            Body(state = state, composer = composer, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun LetterBar(state: ComposerState, composer: Composer, onDiscard: () -> Unit) {
    val texts = MailTexts.composer
    val picker = LocalFilePicker.current
    val scope = rememberCoroutineScope()
    val title = texts.attach.text()
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconAction(
            label = texts.send,
            icon = Lucide.Send,
            onClick = composer::send,
            isEnabled = state.isEditable,
            isLabelled = true,
            variant = ButtonVariant.Default,
        )
        IconAction(
            label = texts.attach,
            icon = Lucide.Paperclip,
            onClick = {
                val _ = scope.launch {
                    val picked = picker.pick(FileRequest(title = title))
                    val _ = composer.attach(picked.getOrNull().orEmpty())
                }
            },
            isEnabled = state.isEditable,
            isLabelled = true,
        )
        IconAction(
            label = texts.discard.confirm,
            icon = Lucide.Trash,
            onClick = onDiscard,
            isEnabled = state.isEditable,
            isLabelled = true,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (state.isSending) Spinner()
        SavingNote(state)
    }
}

@Composable
private fun SavingNote(state: ComposerState) {
    val isStored = state.draft.stored != null && !state.isUnsaved
    val note = MailTexts.composer.saving.takeIf { state.isSaving } ?: MailTexts.composer.saved.takeIf { isStored }
    note?.let { text ->
        Text(
            text = text.text(),
            style = tinyText(),
            color = Theme.current.colors.content.subtle,
        )
    }
}

@Composable
private fun Address(state: ComposerState, composer: Composer) {
    val texts = MailTexts.composer
    val hasCopies = state.cc.isNotBlank() || state.bcc.isNotBlank()
    var isCopying by remember { mutableStateOf(false) }
    if (state.accounts.size > 1) AddressLine(texts.from) { Sender(state, composer::from) }
    AddressLine(
        label = texts.to,
        extra = {
            if (!isCopying && !hasCopies) {
                TextAction(label = texts.copies, onClick = { isCopying = true }, variant = ButtonVariant.Ghost)
            }
        },
    ) { Receivers(text = state.to, state = state, onChange = composer::to) }
    if (isCopying || hasCopies) {
        AddressLine(texts.cc) { Receivers(text = state.cc, state = state, onChange = composer::cc) }
        AddressLine(texts.bcc) { Receivers(text = state.bcc, state = state, onChange = composer::bcc) }
    }
    val name = texts.subject.text()
    AddressLine(texts.subject) {
        Input(
            value = state.draft.subject,
            onValueChange = composer::subject,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = name },
            enabled = state.isEditable,
        )
    }
}

@Composable
private fun AddressLine(label: Message, extra: @Composable () -> Unit = {}, field: @Composable () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label.text(),
            modifier = Modifier.width(64.dp),
            style = smallText(),
            color = Theme.current.colors.content.subtle,
        )
        Box(modifier = Modifier.weight(1f)) { field() }
        extra()
    }
}

@Composable
private fun Receivers(text: String, state: ComposerState, onChange: (String) -> Unit) {
    RecipientField(text = text, onTextChange = onChange, contacts = state.contacts, isEnabled = state.isEditable)
}

@Composable
private fun Sender(state: ComposerState, onChoose: (Account) -> Unit) {
    Select(selected = state.account, onSelectedChange = onChoose, enabled = state.isEditable) {
        state.accounts.forEach { account -> option(value = account, label = account.label) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttachedFiles(state: ComposerState, composer: Composer) {
    if (state.draft.attachments.isEmpty()) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        state.draft.attachments.forEach { attachment ->
            TagsInputTag(
                text = "${attachment.name} (${attachment.shownSize})",
                onRemove = { composer.detach(attachment) },
                enabled = state.isEditable,
            )
        }
    }
}

@Composable
private fun Body(state: ComposerState, composer: Composer, modifier: Modifier) {
    val name = MailTexts.composer.text.text()
    Textarea(
        value = state.draft.text,
        onValueChange = composer::text,
        modifier = modifier.fillMaxSize().semantics { contentDescription = name },
        enabled = state.isEditable,
        style = textareaStyle().copy(maxHeight = Dp.Infinity, borderWidth = 0.dp, ringWidth = 0.dp),
    )
}
