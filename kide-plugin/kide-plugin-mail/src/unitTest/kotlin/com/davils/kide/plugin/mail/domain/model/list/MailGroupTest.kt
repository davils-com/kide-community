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
import com.davils.kide.plugin.mail.fixture.summaryOf
import com.davils.kide.plugin.mail.infrastructure.brief
import com.davils.kide.plugin.mail.infrastructure.shown
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

private val CALENDAR: MailCalendar = MailCalendar(
    today = LocalDate.parse("2027-01-07"),
    zone = ZoneOffset.UTC,
    firstDay = DayOfWeek.MONDAY,
)

private val NOON: Instant = Instant.parse("2027-01-07T12:00:00Z")

private val THREADS: List<List<List<Long>>> = listOf(listOf(listOf(4, 5), listOf(3, 2, 1)), listOf(listOf(6)))

private fun idsOf(mails: List<MailSummary>, isThreaded: Boolean = true): List<List<List<Long>>> {
    val groups = MailGroup.of(mails = mails, isThreaded = isThreaded, calendar = CALENDAR)
    return groups.map { group -> group.threads.map { thread -> thread.mails.map { mail -> mail.key.uid } } }
}

class MailGroupTest : FunSpec({
    context("the heading a mail stands under") {
        withData(
            ts = listOf(
                "2027-01-08T00:00:00Z" to Period.Today,
                "2027-01-07T00:00:00Z" to Period.Today,
                "2027-01-06T23:59:59Z" to Period.Yesterday,
                "2027-01-05T23:59:59Z" to Period.ThisWeek,
                "2027-01-04T00:00:00Z" to Period.ThisWeek,
                "2027-01-03T23:59:59Z" to Period.LastWeek,
                "2026-12-28T00:00:00Z" to Period.LastWeek,
                "2026-12-27T23:59:59Z" to Period.Month(YearMonth.parse("2026-12")),
            ),
        ) { (time, period) -> CALENDAR.periodOf(Instant.parse(time)) shouldBe period }
    }

    context("a conversation") {
        test("joins a mail with its answers, newest first, even when one between is missing") {
            val mails = listOf(
                summaryOf(uid = 1, sentAt = NOON - 30.hours),
                summaryOf(uid = 2, sentAt = NOON - 2.hours, replyTo = "1"),
                summaryOf(uid = 3, sentAt = NOON - 1.hours, replyTo = "2"),
                summaryOf(uid = 4, sentAt = NOON, replyTo = "lost"),
                summaryOf(uid = 5, sentAt = NOON - 3.hours, replyTo = "lost"),
                summaryOf(uid = 6, sentAt = NOON - 40.hours, id = null),
            )
            idsOf(mails) shouldBe THREADS
            idsOf(mails, isThreaded = false).sumOf { group -> group.size } shouldBe mails.size
        }

        test("ends when two mails claim to answer each other") {
            val mails = listOf(
                summaryOf(uid = 1, sentAt = NOON, replyTo = "2"),
                summaryOf(uid = 2, sentAt = NOON, replyTo = "1"),
            )
            val threads = idsOf(mails).flatten()
            threads.flatten().sorted() shouldBe listOf(1L, 2L)
        }
    }

    context("the time of a mail") {
        test("is an hour today and a date before") {
            val zone = ZoneId.systemDefault()
            val today = MailCalendar(zone = zone).dateOf(NOON)
            NOON.brief(today = today, locale = Locale.GERMANY).contains(":") shouldBe true
            NOON.brief(today = today.plusDays(1), locale = Locale.GERMANY).contains(":") shouldBe false
            YearMonth.parse("2026-12").shown(Locale.GERMANY) shouldBe "Dezember 2026"
        }
    }
})
