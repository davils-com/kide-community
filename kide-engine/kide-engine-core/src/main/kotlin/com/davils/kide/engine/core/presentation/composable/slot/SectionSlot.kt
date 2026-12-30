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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.composable.PluginImage
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardScope
import com.davils.kiro.ui.components.card.CardSize
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

private val TALLEST: Dp = 240.dp

private val IMAGE: Dp = 16.dp

@Composable
internal fun <C : Any> SectionSlot(slot: Slot<C>, modifier: Modifier = Modifier, scopeOf: (PageAccess) -> C) {
    val contributions = contributionsTo(slot).ifEmpty { return }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 4f)),
    ) {
        EachContribution(contributions) { contribution ->
            Card(size = CardSize.Sm) {
                CardHeader { Origin(contribution) }
                CardContent {
                    Box(modifier = Modifier.fillMaxWidth().heightIn(max = TALLEST).clipToBounds()) {
                        SlotContent(contribution = contribution, scopeOf = scopeOf)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardScope.Origin(contribution: Contribution<*>) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 2f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PluginImage(icon = contribution.icon, size = IMAGE)
        CardTitle(contribution.injection.name)
    }
}
