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

package com.davils.kide.plugin.mail.presentation.mailbox.command

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.folder.titleOf
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Ellipsis
import com.davils.kiro.ui.icons.lucide.FolderInput
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MailPlus
import com.davils.kiro.ui.icons.lucide.RefreshCw

@Composable
internal fun CommandBar(state: MailState, controller: MailController) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().background(Theme.current.colors.surface.sunken)) {
        val isLabelled = maxWidth >= LABELLED
        val isRoomy = maxWidth >= ROOMY
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconAction(
                label = MailTexts.write,
                icon = Lucide.MailPlus,
                onClick = controller::write,
                isLabelled = isRoomy,
                variant = ButtonVariant.Default,
            )
            Divider()
            MailButtons(state = state, controller = controller, isLabelled = isLabelled, isRoomy = isRoomy)
            Spacer(modifier = Modifier.weight(1f))
            SearchField(state, controller)
            IconAction(
                label = MailTexts.refresh,
                icon = Lucide.RefreshCw,
                onClick = controller::refresh,
                isEnabled = !state.isLoading,
            )
        }
    }
}

@Composable
private fun MailButtons(state: MailState, controller: MailController, isLabelled: Boolean, isRoomy: Boolean) {
    val set = CommandSet(state, controller)
    set.removing.forEach { command -> CommandButton(command, isLabelled) }
    if (!isRoomy) return MoreMenu(state, controller)
    MoveMenu(state = state, controller = controller, isEnabled = set.isMovable, isLabelled = isLabelled)
    Divider()
    set.answering.forEach { command -> CommandButton(command, isLabelled) }
    Divider()
    set.marking.forEach { command -> CommandButton(command, isLabelled) }
}

@Composable
private fun CommandButton(command: MailCommand, isLabelled: Boolean) {
    IconAction(
        label = command.label,
        icon = command.icon,
        onClick = command.run,
        isEnabled = command.isEnabled,
        isLabelled = isLabelled,
    )
}

@Composable
private fun MoveMenu(state: MailState, controller: MailController, isEnabled: Boolean, isLabelled: Boolean) {
    var isOpen by remember { mutableStateOf(false) }
    val targets = state.targets.map { folder -> titleOf(folder) to folder }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { isOpen = it },
        trigger = {
            IconAction(
                label = MailTexts.move,
                icon = Lucide.FolderInput,
                onClick = { isOpen = !isOpen },
                isEnabled = isEnabled,
                isLabelled = isLabelled,
            )
        },
    ) { targets(targets, controller.commands::move) }
}

@Composable
private fun MoreMenu(state: MailState, controller: MailController) {
    var isOpen by remember { mutableStateOf(false) }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { isOpen = it },
        trigger = {
            IconAction(label = MailTexts.more.actions, icon = Lucide.Ellipsis, onClick = { isOpen = !isOpen })
        },
        content = mailMenu(state, controller),
    )
}

@Composable
private fun SearchField(state: MailState, controller: MailController) {
    Input(
        value = state.query,
        onValueChange = controller::search,
        modifier = Modifier.width(220.dp).onPreviewKeyEvent { event ->
            val isEnter = event.key == Key.Enter && event.type == KeyEventType.KeyDown
            if (isEnter) controller.refresh()
            isEnter
        },
        placeholder = MailTexts.search.text(),
    )
}

@Composable
private fun Divider() {
    Separator(modifier = Modifier.padding(horizontal = 6.dp).height(20.dp), orientation = Orientation.Vertical)
}

private val LABELLED: Dp = 1_240.dp
private val ROOMY: Dp = 720.dp
