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

package com.davils.kide.plugin.mail.domain.model.list

import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kiro.application.core.domain.DomainModel

internal class MailGroup(val period: Period, val threads: List<MailThread>) : DomainModel {
    override fun toString(): String = "MailGroup(period=$period, threads=${threads.size})"

    companion object {
        fun of(mails: List<MailSummary>, isThreaded: Boolean, calendar: MailCalendar): List<MailGroup> {
            val sorted = mails.sortedByDescending(MailSummary::sentAt)
            val known = sorted.mapNotNull { mail -> mail.messageId?.let { id -> id to mail } }.toMap()
            val threads = sorted.groupBy { mail -> rootOf(mail, known).takeIf { isThreaded } ?: mail.key.id }
            val found = threads.map { (id, members) -> MailThread(id = id, mails = members) }
            val periods = found.groupBy { thread -> calendar.periodOf(thread.newest.sentAt) }
            return periods.map { (period, members) -> MailGroup(period = period, threads = members) }
        }

        private fun rootOf(mail: MailSummary, known: Map<String, MailSummary>): String {
            val seen = mutableSetOf<String>()
            val chain = generateSequence(mail) { found -> found.inReplyTo?.takeIf(seen::add)?.let(known::get) }
            val oldest = chain.last()
            return oldest.inReplyTo ?: oldest.messageId ?: oldest.key.id
        }
    }
}
