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

import com.davils.kide.plugin.mail.domain.model.draft.DraftKind
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Archive
import com.davils.kiro.ui.icons.lucide.Flag
import com.davils.kiro.ui.icons.lucide.FlagOff
import com.davils.kiro.ui.icons.lucide.Forward
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Mail
import com.davils.kiro.ui.icons.lucide.MailOpen
import com.davils.kiro.ui.icons.lucide.Reply
import com.davils.kiro.ui.icons.lucide.ReplyAll
import com.davils.kiro.ui.icons.lucide.Trash

internal class CommandSet(private val state: MailState, private val controller: MailController) {
    private val isAny: Boolean = state.pick.keys.isNotEmpty()
    private val isOpen: Boolean = state.content != null && state.folder?.role != FolderRole.Drafts

    val isMovable: Boolean get() = isAny && state.targets.isNotEmpty()

    val removing: List<MailCommand> = listOf(
        MailCommand(
            label = MailTexts.delete,
            icon = Lucide.Trash,
            isEnabled = isAny,
            isDestructive = true,
            run = controller.commands::delete,
        ),
        MailCommand(
            label = MailTexts.archive,
            icon = Lucide.Archive,
            isEnabled = isAny && state.folder?.role != FolderRole.Archive,
            run = controller.commands::archive,
        ),
    )

    val answering: List<MailCommand> = listOf(
        answer(label = MailTexts.reply, icon = Lucide.Reply, kind = DraftKind.Reply),
        answer(label = MailTexts.replyAll, icon = Lucide.ReplyAll, kind = DraftKind.ReplyAll),
        answer(label = MailTexts.forward, icon = Lucide.Forward, kind = DraftKind.Forward),
    )

    val marking: List<MailCommand>
        get() {
            val isRead = state.picked.all { mail -> mail.isRead }
            val isFlagged = state.picked.all { mail -> mail.isFlagged } && isAny
            return listOf(
                MailCommand(
                    label = MailTexts.markUnread.takeIf { isRead } ?: MailTexts.markRead,
                    icon = Lucide.Mail.takeIf { isRead } ?: Lucide.MailOpen,
                    isEnabled = isAny,
                    run = { controller.commands.markRead(!isRead) },
                ),
                MailCommand(
                    label = MailTexts.unflag.takeIf { isFlagged } ?: MailTexts.flag,
                    icon = Lucide.FlagOff.takeIf { isFlagged } ?: Lucide.Flag,
                    isEnabled = isAny,
                    run = { controller.commands.flag(!isFlagged) },
                ),
            )
        }

    private fun answer(label: Message, icon: IconGraphic, kind: DraftKind): MailCommand =
        MailCommand(label = label, icon = icon, isEnabled = isOpen, run = { controller.answer(kind) })
}
