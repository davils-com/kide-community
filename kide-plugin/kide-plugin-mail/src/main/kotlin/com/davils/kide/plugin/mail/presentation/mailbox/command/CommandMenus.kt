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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.presentation.folder.iconOf
import com.davils.kide.plugin.mail.presentation.folder.titleOf
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.FolderInput
import com.davils.kiro.ui.icons.lucide.Lucide

internal fun MenuScope.commands(commands: List<MailCommand>, textOf: (Message) -> String) {
    commands.forEach { command ->
        item(
            label = textOf(command.label),
            icon = command.icon,
            enabled = command.isEnabled,
            variant = MenuItemVariant.Destructive.takeIf { command.isDestructive } ?: MenuItemVariant.Default,
            onClick = command.run,
        )
    }
}

internal fun MenuScope.targets(folders: List<Pair<String, Folder>>, onMove: (Folder) -> Unit) {
    folders.forEach { (title, folder) ->
        item(label = title, icon = iconOf(folder), key = folder.name, onClick = { onMove(folder) })
    }
}

@Composable
internal fun mailMenu(state: MailState, controller: MailController): MenuScope.() -> Unit {
    val set = CommandSet(state, controller)
    val all = set.answering + set.marking + set.removing
    val names = all.associate { command -> command.label to command.label.text() }
    val targets = state.targets.map { folder -> titleOf(folder) to folder }
    val move = MailTexts.move.text()
    return {
        commands(set.answering, names::getValue)
        separator()
        commands(set.marking, names::getValue)
        separator()
        sub(label = move, icon = Lucide.FolderInput, enabled = set.isMovable) {
            targets(targets, controller.commands::move)
        }
        commands(set.removing.reversed(), names::getValue)
    }
}
