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

import com.davils.kiro.application.core.domain.DomainModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant

internal class MailCalendar(
    val today: LocalDate = LocalDate.now(),
    private val zone: ZoneId = ZoneId.systemDefault(),
    firstDay: DayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek,
) : DomainModel {
    private val week: LocalDate = today.with(TemporalAdjusters.previousOrSame(firstDay))

    fun dateOf(instant: Instant): LocalDate = LocalDate.ofInstant(instant.toJavaInstant(), zone)

    fun written(instant: Instant): String {
        val format = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        return format.withZone(zone).format(instant.toJavaInstant())
    }

    fun periodOf(instant: Instant): Period {
        val date = dateOf(instant)
        val starts = listOf(
            Period.Today to today,
            Period.Yesterday to today.minusDays(1),
            Period.ThisWeek to week,
            Period.LastWeek to week.minusWeeks(1),
        )
        val found = starts.firstOrNull { (_, start) -> date >= start }
        return found?.first ?: Period.Month(YearMonth.from(date))
    }
}
