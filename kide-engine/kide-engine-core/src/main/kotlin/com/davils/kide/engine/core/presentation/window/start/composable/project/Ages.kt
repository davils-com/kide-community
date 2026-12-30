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

package com.davils.kide.engine.core.presentation.window.start.composable.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.format.RelativeUnit
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.core.translation.text
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private val MINUTE: Duration = 1.minutes
private const val WEEK: Int = 7
private const val MONTH: Int = 30
private const val YEAR: Int = 365

@Composable
internal fun rememberNow(clock: Clock = Clock.System): Instant {
    val now by produceState(initialValue = clock.now(), clock) {
        while (true) {
            delay(MINUTE)
            value = clock.now()
        }
    }
    return now
}

@Composable
internal fun ageOf(opened: Instant, now: Instant): String {
    val age = now - opened
    val texts = EngineTexts.start.projects
    if (age < MINUTE) return texts.now.text()
    val [amount, unit] = agesOf(age).first { (amount) -> amount > 0 }
    return LocalFormats.current.relative(amount = -amount, unit = unit)
}

private fun agesOf(age: Duration): List<Pair<Long, RelativeUnit>> {
    val days = age.inWholeDays
    return listOf(
        days / YEAR to RelativeUnit.Year,
        days / MONTH to RelativeUnit.Month,
        days / WEEK to RelativeUnit.Week,
        days to RelativeUnit.Day,
        age.inWholeHours to RelativeUnit.Hour,
        age.inWholeMinutes to RelativeUnit.Minute,
    )
}
