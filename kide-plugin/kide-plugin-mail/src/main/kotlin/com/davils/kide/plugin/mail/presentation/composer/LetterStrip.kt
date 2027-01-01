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

package com.davils.kide.plugin.mail.presentation.composer

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.smallText
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MailOpen
import com.davils.kiro.ui.icons.lucide.Pencil
import com.davils.kiro.ui.icons.lucide.X

@Composable
internal fun LetterStrip(state: MailState, letters: Letters) {
    val shown by letters.state.collectAsState()
    Separator()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Theme.current.colors.surface.sunken)
            .horizontalScroll(rememberScrollState())
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StripTab(
            title = titleOf(state.summary),
            icon = Lucide.MailOpen,
            isShown = shown.current == null,
            onClick = { letters.show(null) },
        )
        shown.open.forEach { composer ->
            key(composer.id) {
                val letter by composer.state.collectAsState()
                StripTab(
                    title = letter.draft.subject.ifBlank { MailTexts.composer.title.text() },
                    icon = Lucide.Pencil,
                    isShown = shown.current == composer,
                    onClick = { letters.show(composer.id) },
                    onClose = { letters.close(composer.id) },
                )
            }
        }
    }
}

@Composable
private fun titleOf(summary: MailSummary?): String {
    val subject = summary?.subject.orEmpty()
    return subject.ifBlank { MailTexts.title.text() }
}

@Composable
private fun StripTab(
    title: String,
    icon: IconGraphic,
    isShown: Boolean,
    onClick: () -> Unit,
    onClose: (() -> Unit)? = null,
) {
    val surface = Theme.current.colors.surface
    val color = surface.raised.takeIf { isShown } ?: Color.Transparent
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .selectable(selected = isShown, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
        Text(
            text = title,
            modifier = Modifier.widthIn(max = 180.dp),
            style = smallText(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (onClose != null) IconAction(label = MailTexts.composer.close, icon = Lucide.X, onClick = onClose)
    }
}
