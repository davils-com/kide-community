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
import com.davils.kide.plugin.mail.fixture.summaryOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private const val MANY: Int = 9
private const val OTHERS: Int = 3
private const val FOURTH: Long = 4
private const val FIFTH: Long = 5
private const val SIXTH: Long = 6
private const val SEVENTH: Long = 7
private const val EIGHTH: Long = 8

private fun stretchOf(vararg times: Long, total: Int = times.size): MailStretch {
    val mails = times.map { time -> summaryOf(uid = time, sentAt = Instant.fromEpochSeconds(time)) }
    return MailStretch(start = 0, page = MailPage(mails = mails, total = total))
}

private fun timesOf(page: MailPage): List<Long> = page.mails.map(MailSummary::sentAt).map(Instant::epochSeconds)

class MailStretchTest : FunSpec({
    context("the mails of several accounts") {
        test("stand in one order, the newest first") {
            val page = MailStretch.merged(listOf(stretchOf(FIFTH, 1), stretchOf(FOURTH, 2)), problem = Problem.Offline)
            timesOf(page) shouldBe listOf(FIFTH, FOURTH, 2L, 1L)
            page.total shouldBe page.mails.size
            page.problem shouldBe Problem.Offline
        }

        test("wait while another account may still have newer ones") {
            val busy = stretchOf(EIGHTH, SEVENTH, SIXTH, total = MANY)
            val page = MailStretch.merged(listOf(busy, stretchOf(SEVENTH, 2, 1)), problem = null)
            timesOf(page) shouldBe listOf(EIGHTH, SEVENTH, SEVENTH, SIXTH)
            page.total shouldBe MANY + OTHERS
        }
    }
})
