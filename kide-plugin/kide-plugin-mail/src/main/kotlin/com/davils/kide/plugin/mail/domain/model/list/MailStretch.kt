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

import com.davils.kide.plugin.mail.domain.model.mail.MailPage
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.domain.DomainModel
import kotlin.time.Instant

internal class MailStretch(val start: Int, val page: MailPage) : DomainModel {
    private val hasMore: Boolean get() = page.mails.isNotEmpty() && start + page.mails.size < page.total

    private val oldest: Instant
        get() {
            val mails = page.mails
            return mails.last().sentAt
        }

    private fun until(edge: MailStretch): List<MailSummary> {
        val isEdge = this === edge
        return page.mails.takeWhile { mail -> isEdge || mail.sentAt >= edge.oldest }
    }

    override fun toString(): String = "MailStretch(start=$start, page=$page)"

    companion object {
        fun merged(stretches: List<MailStretch>, problem: Problem?): MailPage {
            val open = stretches.filter(MailStretch::hasMore)
            val edge = open.maxByOrNull(MailStretch::oldest)
            val mails = stretches.flatMap { stretch -> edge?.let(stretch::until) ?: stretch.page.mails }
            return MailPage(
                mails = mails.sortedByDescending(MailSummary::sentAt),
                total = stretches.sumOf { stretch -> stretch.page.total },
                problem = problem,
            )
        }
    }
}
