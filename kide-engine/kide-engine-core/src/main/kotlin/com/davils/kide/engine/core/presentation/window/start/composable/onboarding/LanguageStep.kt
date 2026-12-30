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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kide.engine.core.presentation.composable.labelOf
import com.davils.kide.engine.core.presentation.window.start.controller.onboarding.OnboardingState
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.radiogroup.RadioGroup
import com.davils.kiro.ui.components.radiogroup.RadioGroupCard
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text

private const val SYSTEM: String = ""
private const val COLUMNS: Int = 2

@Composable
internal fun LanguageStep(state: OnboardingState, onChoose: (String?) -> Unit) {
    val language = state.speech.language
    val texts = EngineTexts.start.onboarding.language
    val follow = EngineTexts.settings.language.system
    val system = SYSTEM to follow.text()
    val options = listOf(system) + state.speech.options.map { option -> option.tag to labelOf(option) }
    val spacing = Theme.current.spacing
    ChoiceStep(
        title = texts.title,
        description = texts.description,
        isEnforced = language.isEnforced,
        isFailed = state.isFailed,
        size = Theme.current.typography.scale.xl3,
    ) {
        RadioGroup(
            selected = language.value ?: SYSTEM,
            onSelectedChange = { tag -> onChoose(tag.ifEmpty { null }) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !language.isEnforced,
        ) {
            options.chunked(COLUMNS).forEachIndexed { index, row ->
                Row(
                    modifier = Modifier.entering(order = index + 2),
                    horizontalArrangement = Arrangement.spacedBy(spacing(steps = 3f)),
                ) {
                    row.forEach { [tag, name] ->
                        RadioGroupCard(
                            value = tag,
                            title = name,
                            modifier = Modifier.weight(1f),
                            orientation = Orientation.Horizontal,
                        )
                    }
                    repeat(COLUMNS - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}
