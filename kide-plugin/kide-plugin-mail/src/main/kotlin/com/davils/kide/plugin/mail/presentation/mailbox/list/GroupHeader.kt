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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.list.Period
import com.davils.kide.plugin.mail.infrastructure.shown
import com.davils.kide.plugin.mail.presentation.composable.tinyText
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun GroupHeader(header: ListLine.Header, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = Lucide.ChevronRight.takeIf { header.isCollapsed } ?: Lucide.ChevronDown
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
        Text(text = titleOf(header.period), style = tinyText(FontWeight.SemiBold))
        if (header.isCollapsed) {
            Text(
                text = "${header.count}",
                style = tinyText(),
                color = Theme.current.colors.content.subtle,
            )
        }
    }
}

@Composable
private fun titleOf(period: Period): String = when (period) {
    Period.Today -> MailTexts.period.today.text()
    Period.Yesterday -> MailTexts.period.yesterday.text()
    Period.ThisWeek -> MailTexts.period.thisWeek.text()
    Period.LastWeek -> MailTexts.period.lastWeek.text()
    is Period.Month -> period.month.shown()
}
