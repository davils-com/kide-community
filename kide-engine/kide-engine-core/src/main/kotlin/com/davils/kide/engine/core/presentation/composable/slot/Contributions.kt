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

package com.davils.kide.engine.core.presentation.composable.slot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.flowOf

internal val NoContributions: LiveValue<List<Contribution<*>>> =
    liveValueOf(changes = flowOf(emptyList())) { emptyList() }

internal val LocalContributions: ProvidableCompositionLocal<LiveValue<List<Contribution<*>>>> =
    staticCompositionLocalOf { NoContributions }

@Composable
internal fun <C : Any> contributionsTo(slot: Slot<C>): List<Contribution<C>> {
    val source = LocalContributions.current
    val all by source.changes.collectAsState(initial = source.current())
    val here = all.mapNotNull { contribution -> contribution.at(slot) }
    return here.filter { contribution -> contribution.injection.isShown }
}

@Suppress("UNCHECKED_CAST")
private fun <C : Any> Contribution<*>.at(slot: Slot<C>): Contribution<C>? =
    (this as Contribution<C>).takeIf { injection.slot === slot }
