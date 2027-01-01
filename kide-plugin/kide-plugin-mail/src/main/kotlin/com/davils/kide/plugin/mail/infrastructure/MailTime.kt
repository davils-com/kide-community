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

package com.davils.kide.plugin.mail.infrastructure

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant

internal fun Instant.shown(locale: Locale = Locale.getDefault()): String =
    written(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT), locale)

internal fun Instant.brief(today: LocalDate = LocalDate.now(), locale: Locale = Locale.getDefault()): String {
    val date = LocalDate.ofInstant(toJavaInstant(), ZoneId.systemDefault())
    val format = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).takeIf { date == today }
    return written(format ?: DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT), locale)
}

internal fun YearMonth.shown(locale: Locale = Locale.getDefault()): String =
    DateTimeFormatter.ofPattern("LLLL yyyy", locale).format(this)

private fun Instant.written(format: DateTimeFormatter, locale: Locale): String {
    val local = format.withLocale(locale).withZone(ZoneId.systemDefault())
    return local.format(toJavaInstant())
}
