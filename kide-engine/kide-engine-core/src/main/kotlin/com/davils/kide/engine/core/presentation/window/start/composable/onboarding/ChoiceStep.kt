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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.core.typography.TextSize
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide

private const val LAST: Int = 8

@Composable
internal fun ChoiceStep(
    title: Message,
    description: Message,
    isEnforced: Boolean,
    isFailed: Boolean,
    size: TextSize = Theme.current.typography.scale.xl4,
    content: @Composable () -> Unit,
) {
    val hint = EngineTexts.settings.enforced.takeIf { isEnforced } ?: description
    val later = EngineTexts.start.onboarding.later
    val spacing = Theme.current.spacing
    ScrollArea(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing(steps = 1f)),
            verticalArrangement = Arrangement.spacedBy(spacing(steps = 6f)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing(steps = 3f))) {
                StepHeading(title = title, modifier = Modifier.entering(order = 0), size = size)
                StepText(message = hint, modifier = Modifier.entering(order = 1))
            }
            if (isFailed) NotSaved()
            content()
            Text(
                text = later.text(),
                modifier = Modifier.entering(order = LAST),
                color = Theme.current.colors.content.subtle,
            )
        }
    }
}

@Composable
private fun NotSaved() {
    val texts = EngineTexts.settings.failure
    Alert(variant = AlertVariant.Destructive, icon = Lucide.Info) {
        AlertTitle(texts.title.text())
        AlertDescription(texts.description.text())
    }
}
