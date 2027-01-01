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

import com.davils.kide.plugin.mail.domain.model.list.MailCalendar
import com.davils.kide.plugin.mail.domain.model.list.MailGroup
import com.davils.kide.plugin.mail.domain.model.list.MailThread
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.presentation.mailbox.MailState

internal class MailListing private constructor(val lines: List<ListLine>) {
    val order: List<MailKey> get() = lines.filterIsInstance<ListLine.Row>().map { row -> row.mail.key }

    fun mail(key: MailKey): MailSummary? =
        lines.filterIsInstance<ListLine.Row>().firstOrNull { row -> row.mail.key == key }?.mail

    companion object {
        fun of(state: MailState, calendar: MailCalendar = MailCalendar()): MailListing {
            val mails = state.mails.filter { mail -> mail.hasAttachments || state.filter != MailFilter.Attached }
            val groups = MailGroup.of(mails = mails, isThreaded = state.preferences.isThreaded, calendar = calendar)
            return MailListing(groups.flatMap { group -> linesOf(group, state) })
        }

        private fun linesOf(group: MailGroup, state: MailState): List<ListLine> {
            val isCollapsed = group.period.id in state.collapsed
            val header = ListLine.Header(
                period = group.period,
                count = group.threads.sumOf { thread -> thread.mails.size },
                isCollapsed = isCollapsed,
            )
            val rows = group.threads.takeUnless { isCollapsed }.orEmpty()
            return listOf(header) + rows.flatMap { thread -> rowsOf(thread, state) }
        }

        private fun rowsOf(thread: MailThread, state: MailState): List<ListLine> {
            if (thread.isSingle) return listOf(ListLine.Row(thread.newest))
            val isExpanded = thread.id in state.expanded
            val head = ListLine.Row(mail = thread.newest, thread = thread, isExpanded = isExpanded)
            val others = thread.mails.drop(1).filter { isExpanded }
            return listOf(head) + others.map { mail -> ListLine.Row(mail = mail, isNested = true) }
        }
    }
}
