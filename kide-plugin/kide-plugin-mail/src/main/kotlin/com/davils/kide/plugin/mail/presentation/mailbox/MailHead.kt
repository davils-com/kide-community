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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kide.plugin.mail.infrastructure.shown
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.smallText
import com.davils.kide.plugin.mail.presentation.composable.tinyText
import com.davils.kide.plugin.mail.presentation.contact.Contacts
import com.davils.kide.plugin.mail.presentation.mailbox.command.MailCommand
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.avatar.AvatarSize
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.UserPlus

@Composable
internal fun MailHead(content: MailContent, answers: List<MailCommand>, contacts: Contacts) {
    val sender = content.from
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(size = AvatarSize.Lg) { Text(sender?.initials.orEmpty()) }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = sender?.written.orEmpty(),
                style = smallText(FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Receivers(content)
        }
        Column(horizontalAlignment = Alignment.End) {
            Row {
                KeepSender(content, contacts)
                answers.forEach { command ->
                    IconAction(
                        label = command.label,
                        icon = command.icon,
                        onClick = command.run,
                        isEnabled = command.isEnabled,
                    )
                }
            }
            Text(
                text = content.sentAt?.shown().orEmpty(),
                style = tinyText(),
                color = Theme.current.colors.content.subtle,
            )
        }
    }
}

@Composable
private fun Receivers(content: MailContent) {
    var isOpen by remember(content.key) { mutableStateOf(false) }
    val people = content.to + content.cc
    if (people.isEmpty()) return
    val names = people.joinToString { person -> person.label.takeUnless { isOpen } ?: person.written }
    Text(
        text = MailTexts.to(names).text(),
        modifier = Modifier.clickable { isOpen = !isOpen },
        style = tinyText(),
        color = Theme.current.colors.content.subtle,
        maxLines = OPEN_LINES.takeIf { isOpen } ?: 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun KeepSender(content: MailContent, contacts: Contacts) {
    val state by contacts.state.collectAsState()
    val sender = content.from ?: return
    if (state.people.any { person -> person.key == sender.key }) return
    IconAction(label = MailTexts.contacts.keep, icon = Lucide.UserPlus, onClick = { contacts.keep(sender) })
}

private const val OPEN_LINES: Int = 8
