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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

private val WIDEST: Dp = 240.dp

private const val TALL: Float = 9f

@Composable
internal fun <C : Any> ActionSlot(
    slot: Slot<C>,
    modifier: Modifier = Modifier,
    height: Dp = Theme.current.spacing(steps = TALL),
    scopeOf: (PageAccess) -> C,
) {
    val contributions = contributionsTo(slot).ifEmpty { return }
    val spacing = Theme.current.spacing
    Row(
        modifier = modifier.height(height),
        horizontalArrangement = Arrangement.spacedBy(spacing(steps = 2f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EachContribution(contributions) { contribution ->
            Box(modifier = Modifier.widthIn(max = WIDEST).clipToBounds(), contentAlignment = Alignment.Center) {
                SlotContent(contribution = contribution, scopeOf = scopeOf)
            }
        }
    }
}
