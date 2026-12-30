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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.davils.kide.sdk.core.page.PageAccess

@Composable
internal fun <C : Any> SlotContent(contribution: Contribution<C>, scopeOf: (PageAccess) -> C) {
    val injection = contribution.injection
    val scope = remember(injection, scopeOf) { scopeOf(injection.access) }
    injection.Content(scope)
}

@Composable
internal fun <C : Any> EachContribution(
    contributions: List<Contribution<C>>,
    content: @Composable (Contribution<C>) -> Unit,
) {
    contributions.forEach { contribution -> key(contribution.injection) { content(contribution) } }
}
