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

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.role
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.isShared
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Archive
import com.davils.kiro.ui.icons.lucide.FilePen
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.Inbox
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MailX
import com.davils.kiro.ui.icons.lucide.Send
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun titleOf(folder: Folder): String {
    if (folder.isShared) return MailTexts.folder.shared.text()
    return folder.role?.let { role -> labelOf(role).text() } ?: folder.label
}

internal fun iconOf(folder: Folder): IconGraphic = when (folder.role) {
    FolderRole.Inbox -> Lucide.Inbox
    FolderRole.Drafts -> Lucide.FilePen
    FolderRole.Sent -> Lucide.Send
    FolderRole.Archive -> Lucide.Archive
    FolderRole.Junk -> Lucide.MailX
    FolderRole.Trash -> Lucide.Trash
    null -> Lucide.Folder
}

private fun labelOf(role: FolderRole): Message = when (role) {
    FolderRole.Inbox -> MailTexts.folder.inbox
    FolderRole.Drafts -> MailTexts.folder.drafts
    FolderRole.Sent -> MailTexts.folder.sent
    FolderRole.Archive -> MailTexts.folder.archive
    FolderRole.Junk -> MailTexts.folder.junk
    FolderRole.Trash -> MailTexts.folder.trash
}
