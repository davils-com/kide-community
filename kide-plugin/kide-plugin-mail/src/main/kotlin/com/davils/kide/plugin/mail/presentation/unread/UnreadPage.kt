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

package com.davils.kide.plugin.mail.presentation.unread

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.MailActivity
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemSize
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun UnreadPage(actions: MailActions) {
    val accounts = actions.accounts(Unit)
    val activity = actions.activity(Unit)
    val known by accounts.changes.collectAsState(accounts.current())
    val news by activity.changes.collectAsState(activity.current())
    Column(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (known.isEmpty()) Text(MailTexts.welcome.text())
        known.forEach { account -> UnreadRow(account, news) }
    }
}

@Composable
private fun UnreadRow(account: Account, news: MailActivity) {
    val count = MailTexts.unread(news.unread[account.id] ?: 0L)
    val text = MailTexts.disconnected.takeIf { account.id in news.offline } ?: count
    Item(size = ItemSize.Sm) {
        ItemContent {
            ItemTitle(account.label)
            ItemDescription(text.text())
        }
    }
}
