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

package com.davils.kide.plugin.mail.presentation.folder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.SHARED_INBOX
import com.davils.kide.plugin.mail.domain.model.mail.isShared
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.ProblemAlert
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemSize
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Ellipsis
import com.davils.kiro.ui.icons.lucide.FolderPlus
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MailOpen
import com.davils.kiro.ui.icons.lucide.Pencil
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.icons.lucide.Trash
import com.davils.kiro.ui.icons.lucide.Users

@Composable
internal fun FolderList(state: MailState, controller: MailController) {
    val folding by controller.folders.state.collectAsState()
    ScrollArea(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (folding.task == null) ProblemAlert(folding.problem)
            if (state.isUnified) SharedLine(state, controller)
            state.accounts.forEach { account ->
                val isOpen = account.id !in folding.collapsed
                AccountHeader(account = account, isOpen = isOpen, controller = controller)
                if (isOpen) AccountFolders(account = account, state = state, controller = controller)
            }
            Separator(modifier = Modifier.padding(vertical = 8.dp))
            FolderLine(
                label = MailTexts.contacts.title.text(),
                icon = Lucide.Users,
                isShown = state.isShowingContacts,
                onClick = { controller.showContacts(true) },
            )
            FolderLine(
                label = MailTexts.addAccount.text(),
                icon = Lucide.Plus,
                isShown = false,
                onClick = { controller.edit() },
            )
        }
    }
    FolderDialog(controller.folders)
}

@Composable
private fun SharedLine(state: MailState, controller: MailController) {
    val folders = state.folders.values.flatten()
    val inboxes = folders.filter { folder -> folder.role == FolderRole.Inbox }
    FolderLine(
        label = titleOf(SHARED_INBOX),
        icon = iconOf(SHARED_INBOX),
        isShown = state.folder?.isShared == true && !state.isShowingContacts,
        count = inboxes.sumOf(Folder::unread),
        onClick = { controller.choose(SHARED_INBOX) },
    )
}

@Composable
private fun AccountHeader(account: Account, isOpen: Boolean, controller: MailController) {
    var isAsking by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Item(
            modifier = Modifier.weight(1f),
            size = ItemSize.Xs,
            onClick = { controller.folders.toggle(account.id) },
        ) {
            Icon(Lucide.ChevronDown.takeIf { isOpen } ?: Lucide.ChevronRight, contentDescription = null)
            ItemContent { ItemTitle(account.label) }
        }
        val create = MailTexts.folders.create.text()
        val edit = MailTexts.account.edit.text()
        DropdownMenu(
            expanded = isAsking,
            onExpandedChange = { isAsking = it },
            trigger = {
                IconAction(
                    label = MailTexts.more.actions,
                    icon = Lucide.Ellipsis,
                    onClick = { isAsking = !isAsking },
                )
            },
        ) {
            item(
                label = create,
                icon = Lucide.FolderPlus,
                onClick = { controller.folders.ask(FolderTask.Create(account = account.id, parent = null)) },
            )
            item(label = edit, icon = Lucide.Pencil, onClick = { controller.edit(account.id) })
        }
    }
}

@Composable
private fun AccountFolders(account: Account, state: MailState, controller: MailController) {
    state.folders[account.id].orEmpty().forEach { folder ->
        val isCurrent = folder.account == state.folder?.account && folder.name == state.folder.name
        ContextMenu(menu = folderMenu(folder, controller.folders)) {
            FolderLine(
                label = titleOf(folder),
                icon = iconOf(folder),
                isShown = isCurrent && !state.isShowingContacts,
                count = folder.unread,
                depth = folder.depth + 1,
                onClick = { controller.choose(folder) },
            )
        }
    }
}

@Composable
private fun folderMenu(folder: Folder, folders: Folders): MenuScope.() -> Unit {
    val texts = MailTexts.folders
    val read = texts.read.text()
    val create = texts.createInside.text()
    val rename = texts.rename.text()
    val delete = texts.delete.text()
    val isOwn = folder.role == null
    return {
        item(
            label = read,
            icon = Lucide.MailOpen,
            enabled = folder.unread > 0,
            onClick = { folders.read(folder) },
        )
        separator()
        item(
            label = create,
            icon = Lucide.FolderPlus,
            enabled = folder.delimiter != null,
            onClick = { folders.ask(FolderTask.Create(account = folder.account, parent = folder)) },
        )
        item(
            label = rename,
            icon = Lucide.Pencil,
            enabled = isOwn,
            onClick = { folders.ask(FolderTask.Rename(folder)) },
        )
        item(
            label = delete,
            icon = Lucide.Trash,
            enabled = isOwn,
            variant = MenuItemVariant.Destructive,
            onClick = { folders.ask(FolderTask.Delete(folder)) },
        )
    }
}

@Composable
private fun FolderLine(
    label: String,
    icon: IconGraphic,
    isShown: Boolean,
    onClick: () -> Unit,
    count: Long = 0,
    depth: Int = 0,
) {
    Item(
        modifier = Modifier.padding(start = (depth * INDENT).dp),
        variant = ItemVariant.Muted.takeIf { isShown } ?: ItemVariant.Default,
        size = ItemSize.Xs,
        onClick = onClick,
    ) {
        Icon(icon, contentDescription = null)
        ItemContent { ItemTitle(label) }
        if (count > 0) Text(text = "$count", color = Theme.current.colors.accent.content)
    }
}

private const val INDENT: Int = 12
