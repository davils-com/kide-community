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

package com.davils.kide.plugin.mail.presentation.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.MailActivity
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.table.Table
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Pencil
import com.davils.kiro.ui.icons.lucide.Star

@Composable
internal fun AccountTable(state: AccountsState, controller: AccountsController) {
    val texts = MailTexts.account
    val titles = listOf(texts.address, texts.name, texts.incoming, texts.outgoing, MailTexts.accounts.status)
    Table {
        header {
            titles.forEach { title -> cell { OneLine(title.text()) } }
            cell { }
        }
        state.accounts.forEachIndexed { index, account ->
            row(key = account.id, onClick = { controller.edit(account) }) {
                cell { Address(account = account, isStandard = index == 0 && state.accounts.size > 1) }
                cell { OneLine(account.person.name.orEmpty()) }
                cell { OneLine(account.incoming.host) }
                cell { OneLine(account.outgoing.host) }
                cell { Connection(account, state.activity) }
                cell(alignment = Alignment.End) { RowActions(account, controller, isStandard = index == 0) }
            }
        }
    }
}

@Composable
private fun Address(account: Account, isStandard: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OneLine(text = account.person.address, color = Theme.current.colors.content.strong)
        if (isStandard) Badge(variant = BadgeVariant.Secondary) { Text(MailTexts.accounts.standard.text()) }
    }
}

@Composable
private fun Connection(account: Account, activity: MailActivity) {
    val texts = MailTexts.accounts
    val reached = texts.connected.takeIf { account.id in activity.unread } ?: texts.connecting
    val status = MailTexts.disconnected.takeIf { account.id in activity.offline } ?: reached
    OneLine(status.text())
}

@Composable
private fun RowActions(account: Account, controller: AccountsController, isStandard: Boolean) {
    Row {
        if (!isStandard) {
            IconAction(label = MailTexts.accounts.prefer, icon = Lucide.Star, onClick = { controller.prefer(account) })
        }
        IconAction(label = MailTexts.account.edit, icon = Lucide.Pencil, onClick = { controller.edit(account) })
    }
}

@Composable
private fun OneLine(text: String, color: Color = Theme.current.colors.content.subtle) {
    Text(
        text = text,
        modifier = Modifier.widthIn(max = 240.dp),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
