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

package com.davils.kide.plugin.mail.presentation.mailbox.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.isShared
import com.davils.kide.plugin.mail.infrastructure.brief
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.smallText
import com.davils.kide.plugin.mail.presentation.composable.tinyText
import com.davils.kide.plugin.mail.presentation.mailbox.MailCommands
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.avatar.AvatarSize
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Flag
import com.davils.kiro.ui.icons.lucide.FlagOff
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Mail
import com.davils.kiro.ui.icons.lucide.MailOpen
import com.davils.kiro.ui.icons.lucide.Paperclip
import com.davils.kiro.ui.icons.lucide.Reply
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun MailRow(
    row: ListLine.Row,
    state: MailState,
    controller: MailController,
    menu: MenuScope.() -> Unit,
    focus: FocusRequester,
) {
    val mail = row.mail
    val isPicked = mail.key in state.pick.keys
    val window = LocalWindowInfo.current
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val fill = Theme.current.colors.fill
    val color = when (isPicked) {
        true -> Theme.current.colors.accent.soft
        false -> fill.faint.takeIf { isHovered } ?: Color.Transparent
    }
    val opened = {
        focus.requestFocus()
        val keys = window.keyboardModifiers
        when {
            keys.isShiftPressed -> controller.picks.extend(mail)
            keys.isCtrlPressed || keys.isMetaPressed -> controller.picks.toggle(mail)
            !keys.isShiftPressed -> controller.picks.open(mail)
        }
    }
    val pressed = Modifier.pointerInput(mail.key) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val isPress = event.type == PointerEventType.Press
                if (isPress && event.buttons.isSecondaryPressed) controller.picks.only(mail)
            }
        }
    }
    ContextMenu(menu = menu, modifier = pressed) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(color)
                .focusProperties { canFocus = false }
                .hoverable(source)
                .clickable(interactionSource = source, indication = null, onClick = opened)
                .semantics { selected = isPicked },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val accent = Theme.current.colors.accent
            val bar = accent.solid.takeUnless { mail.isRead } ?: Color.Transparent
            Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(bar))
            ThreadToggle(row) { id -> controller.picks.toggleThread(id) }
            Avatar(size = AvatarSize.Sm) { Text(initialsOf(mail, state)) }
            RowTexts(row = row, state = state, isHovered = isHovered, controller = controller)
        }
    }
}

@Composable
private fun ThreadToggle(row: ListLine.Row, onToggle: (String) -> Unit) {
    val thread = row.thread ?: return Spacer(modifier = Modifier.width(28.dp.takeIf { row.isNested } ?: 12.dp))
    IconAction(
        label = MailTexts.thread.collapse.takeIf { row.isExpanded } ?: MailTexts.thread.expand,
        icon = Lucide.ChevronDown.takeIf { row.isExpanded } ?: Lucide.ChevronRight,
        onClick = { onToggle(thread.id) },
    )
}

@Composable
private fun RowTexts(row: ListLine.Row, state: MailState, isHovered: Boolean, controller: MailController) {
    val mail = row.mail
    val weight = FontWeight.Normal.takeIf { mail.isRead } ?: FontWeight.SemiBold
    val style = smallText(weight)
    Column(modifier = Modifier.padding(start = 10.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            val count = row.thread?.let { thread -> " (${thread.mails.size})" }.orEmpty()
            OneLine(text = namesOf(mail, state) + count, style = style, modifier = Modifier.weight(1f))
            if (isHovered) QuickActions(mail, controller)
            if (!isHovered) {
                Text(
                    text = mail.sentAt.brief(),
                    style = tinyText(weight),
                    color = Theme.current.colors.content.subtle,
                    maxLines = 1,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            val subject = mail.subject.ifBlank { MailTexts.noSubject.text() }
            OneLine(text = subject, style = style, modifier = Modifier.weight(1f))
            if (state.folder?.isShared == true) OwnerLabel(mail, state)
            Marks(mail)
        }
    }
}

@Composable
private fun OwnerLabel(mail: MailSummary, state: MailState) {
    val owner = state.accounts.firstOrNull { account -> account.id == mail.key.account }
    Text(
        text = owner?.label.orEmpty(),
        modifier = Modifier.widthIn(max = 120.dp),
        style = tinyText(FontWeight.Normal),
        color = Theme.current.colors.content.subtle,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun Marks(mail: MailSummary) {
    val marks = listOf(
        Lucide.Reply.takeIf { mail.isAnswered },
        Lucide.Paperclip.takeIf { mail.hasAttachments },
    )
    val size = Modifier.size(14.dp)
    marks.filterNotNull().forEach { icon -> Icon(icon, contentDescription = null, modifier = size) }
    if (mail.isFlagged) {
        CompositionLocalProvider(LocalContentColor provides Theme.current.colors.status.critical.solid) {
            Icon(Lucide.Flag, contentDescription = MailTexts.filter.flagged.text(), modifier = size)
        }
    }
}

@Composable
private fun QuickActions(mail: MailSummary, controller: MailController) {
    val quick = { run: MailCommands.() -> Unit ->
        controller.picks.only(mail)
        controller.commands.run()
    }
    Row {
        IconAction(
            label = MailTexts.markUnread.takeIf { mail.isRead } ?: MailTexts.markRead,
            icon = Lucide.Mail.takeIf { mail.isRead } ?: Lucide.MailOpen,
            onClick = { quick { markRead(!mail.isRead) } },
        )
        IconAction(
            label = MailTexts.unflag.takeIf { mail.isFlagged } ?: MailTexts.flag,
            icon = Lucide.FlagOff.takeIf { mail.isFlagged } ?: Lucide.Flag,
            onClick = { quick { flag(!mail.isFlagged) } },
        )
        IconAction(label = MailTexts.delete, icon = Lucide.Trash, onClick = { quick { delete() } })
    }
}

@Composable
private fun OneLine(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

private fun peopleOf(mail: MailSummary, state: MailState): List<Person> =
    mail.to.takeIf { state.isWritten } ?: listOfNotNull(mail.from)

private fun namesOf(mail: MailSummary, state: MailState): String =
    peopleOf(mail, state).joinToString(transform = Person::label)

private fun initialsOf(mail: MailSummary, state: MailState): String {
    val first = peopleOf(mail, state).firstOrNull()
    return first?.initials.orEmpty()
}
