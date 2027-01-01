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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.presentation.composable.AskDialog
import com.davils.kide.plugin.mail.presentation.composable.Question
import com.davils.kide.plugin.mail.presentation.composable.TextAction
import com.davils.kide.plugin.mail.presentation.composer.Letter
import com.davils.kide.plugin.mail.presentation.composer.LetterDialogs
import com.davils.kide.plugin.mail.presentation.composer.LetterStrip
import com.davils.kide.plugin.mail.presentation.contact.ContactsPage
import com.davils.kide.plugin.mail.presentation.folder.FolderList
import com.davils.kide.plugin.mail.presentation.mailbox.command.CommandBar
import com.davils.kide.plugin.mail.presentation.mailbox.list.MailList
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.rememberResizableState
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun MailPage(controller: MailController) {
    val state by controller.state.collectAsState()
    if (state.accounts.isEmpty()) return Welcome(controller)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event -> sendKey(event, controller) }
            .onKeyEvent { event -> pageKey(event, controller) },
    ) {
        CommandBar(state, controller)
        Separator()
        when (state.isShowingContacts) {
            true -> ContactPanels(state, controller)
            false -> MailPanels(state, controller)
        }
    }
    EraseDialog(state, controller)
    LetterDialogs(controller.letters)
}

@Composable
private fun MailPanels(state: MailState, controller: MailController) {
    BoxWithConstraints {
        val isNarrow = maxWidth < NARROW
        key(isNarrow) {
            val folders = FOLDERS.getValue(isNarrow)
            val sizes = rememberResizableState(folders, 30f, 70f - folders)
            ResizablePanelGroup(state = sizes, modifier = Modifier.fillMaxSize()) {
                panel(minSize = 10f) { FolderList(state, controller) }
                panel(minSize = 18f) { MailList(state, controller) }
                panel(minSize = 30f) { ReadingPane(state, controller) }
            }
        }
    }
}

@Composable
private fun ContactPanels(state: MailState, controller: MailController) {
    val sizes = rememberResizableState(17f, 83f)
    ResizablePanelGroup(state = sizes, modifier = Modifier.fillMaxSize()) {
        panel(minSize = 10f) { FolderList(state, controller) }
        panel(minSize = 30f) { ContactsPage(controller.contacts) { controller.showContacts(false) } }
    }
}

@Composable
private fun ReadingPane(state: MailState, controller: MailController) {
    val letters by controller.letters.state.collectAsState()
    val composer = letters.current
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            if (composer == null) {
                MailReader(state = state, controller = controller, isCovered = letters.isAsking)
            }
            if (composer != null) {
                key(composer.id) { Letter(composer) { controller.letters.askDiscard(composer.id) } }
            }
        }
        if (letters.open.isNotEmpty()) LetterStrip(state, controller.letters)
    }
}

@Composable
private fun EraseDialog(state: MailState, controller: MailController) {
    val erasing = Question(
        title = MailTexts.erase.title,
        detail = MailTexts.erase.detail.text(),
        confirm = MailTexts.erase.confirm,
        isDestructive = true,
    )
    AskDialog(
        question = erasing,
        isOpen = state.isErasing,
        onCancel = controller.commands::keep,
        onConfirm = controller.commands::erase,
    )
}

@Composable
private fun Welcome(controller: MailController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(MailTexts.welcome.text())
        TextAction(label = MailTexts.addAccount, onClick = { controller.edit() }, variant = ButtonVariant.Default)
    }
}

private val NARROW: Dp = 900.dp
private val FOLDERS: Map<Boolean, Float> = mapOf(true to 23f, false to 17f)
