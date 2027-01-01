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

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.ProblemAlert
import com.davils.kide.plugin.mail.presentation.composable.TextAction
import com.davils.kide.plugin.mail.presentation.composable.headText
import com.davils.kide.plugin.mail.presentation.folder.titleOf
import com.davils.kide.plugin.mail.presentation.mailbox.MailController
import com.davils.kide.plugin.mail.presentation.mailbox.MailState
import com.davils.kide.plugin.mail.presentation.mailbox.command.mailMenu
import com.davils.kide.plugin.mail.presentation.mailbox.listKey
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.ListFilter
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun MailList(state: MailState, controller: MailController) {
    val focus = remember { FocusRequester() }
    val listing = remember(state.mails, state.filter, state.preferences, state.collapsed, state.expanded) {
        MailListing.of(state)
    }
    val menu = mailMenu(state, controller)
    Column(modifier = Modifier.fillMaxSize()) {
        ListHead(state, controller)
        Separator()
        if (state.problem != null) Box(modifier = Modifier.padding(8.dp)) { ProblemAlert(state.problem) }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .focusRequester(focus)
                .onKeyEvent { event -> listKey(event, controller) }
                .focusable(),
        ) {
            items(items = listing.lines, key = { line -> line.id }) { line ->
                when (line) {
                    is ListLine.Header -> {
                        GroupHeader(line) { controller.picks.toggleGroup(line.id) }
                    }

                    is ListLine.Row -> {
                        MailRow(row = line, state = state, controller = controller, menu = menu, focus = focus)
                    }
                }
            }
            if (state.hasMore) item { TextAction(label = MailTexts.more.load, onClick = controller::loadMore) }
        }
        ListFoot(state, isEmpty = listing.lines.isEmpty())
    }
}

@Composable
private fun ListFoot(state: MailState, isEmpty: Boolean) {
    Column(modifier = Modifier.padding(8.dp)) {
        if (state.isLoading) Spinner()
        if (!state.isLoading && isEmpty && state.problem == null) Text(MailTexts.empty.text())
        if (state.filter == MailFilter.Attached && state.hasMore) {
            Text(text = MailTexts.filter.attachedHint.text(), color = Theme.current.colors.content.subtle)
        }
    }
}

@Composable
private fun ListHead(state: MailState, controller: MailController) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = state.folder?.let { folder -> titleOf(folder) }.orEmpty(),
            modifier = Modifier.weight(1f),
            style = headText(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        FilterMenu(state, controller)
    }
}

@Composable
private fun FilterMenu(state: MailState, controller: MailController) {
    var isOpen by remember { mutableStateOf(false) }
    val names = MailFilter.entries.associateWith { filter -> labelOf(filter).text() }
    val threads = MailTexts.filter.threads.text()
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { isOpen = it },
        trigger = {
            IconAction(
                label = labelOf(state.filter).takeUnless { state.filter == MailFilter.All } ?: MailTexts.filter.title,
                icon = Lucide.ListFilter,
                onClick = { isOpen = !isOpen },
                isLabelled = true,
            )
        },
    ) {
        names.forEach { (filter, name) ->
            radio(label = name, value = filter, selected = state.filter, onSelect = controller::filter)
        }
        separator()
        checkbox(label = threads, checked = state.preferences.isThreaded, onCheckedChange = controller::group)
    }
}

private fun labelOf(filter: MailFilter): Message = when (filter) {
    MailFilter.All -> MailTexts.filter.all
    MailFilter.Unread -> MailTexts.filter.unread
    MailFilter.Flagged -> MailTexts.filter.flagged
    MailFilter.Attached -> MailTexts.filter.attached
}
