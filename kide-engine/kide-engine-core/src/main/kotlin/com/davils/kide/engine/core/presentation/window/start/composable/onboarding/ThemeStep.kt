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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.presentation.composable.icon
import com.davils.kide.engine.core.presentation.composable.label
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingState
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.radiogroup.RadioGroup
import com.davils.kiro.ui.components.radiogroup.RadioGroupCard
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon

@Composable
internal fun ThemeStep(state: OnboardingState, onChoose: (ColorScheme) -> Unit) {
    val scheme = state.display.scheme
    val texts = EngineTexts.start.onboarding.theme
    ChoiceStep(
        title = texts.title,
        description = texts.description,
        isEnforced = scheme.isEnforced,
        isFailed = state.isFailed,
    ) {
        RadioGroup(
            selected = scheme.value,
            onSelectedChange = onChoose,
            modifier = Modifier.fillMaxWidth(),
            enabled = !scheme.isEnforced,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 3f))) {
                ColorScheme.entries.forEach { entry ->
                    RadioGroupCard(
                        value = entry,
                        title = entry.label.text(),
                        modifier = Modifier.weight(1f).entering(order = entry.ordinal + 2),
                        media = { Icon(icon = entry.icon, contentDescription = null) },
                    )
                }
            }
        }
    }
}
