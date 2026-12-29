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

package com.davils.kide.engine.core.presentation.settings.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kide.engine.core.presentation.settings.controller.appearance.AppearanceController
import com.davils.kide.engine.core.presentation.settings.page.form.SettingsField
import com.davils.kide.engine.core.presentation.settings.page.form.SettingsForm
import com.davils.kide.engine.core.presentation.settings.page.form.WholeNumberInput
import com.davils.kide.engine.core.presentation.settings.page.search.Findable
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

private const val PERCENT: Double = 100.0

@Composable
internal fun AppearancePage(controller: AppearanceController) {
    val state by controller.state.collectAsState()
    val texts = EngineTexts.settings.appearance
    val display = state.display
    SettingsForm(title = texts.title, isFailed = state.isFailed) {
        FontSizeField(size = display.fontSize, onChange = controller::resize)
        InterfaceScaleField(scale = display.interfaceScale, onChange = controller::rescale)
        SettingsField(label = texts.preview.label) { Text(texts.preview.sample.text()) }
        Findable(texts.reset) {
            Button(onClick = controller::restore, variant = ButtonVariant.Outline) { Text(texts.reset.text()) }
        }
    }
}

@Composable
private fun FontSizeField(size: Setting<FontSize>, onChange: (FontSize) -> Unit) {
    val texts = EngineTexts.settings.appearance.fontSize
    val range = FontSize.RANGE
    SettingsField(
        label = texts.label,
        hint = texts.hint(smallest = range.first.toLong(), largest = range.last.toLong()),
        isEnforced = size.isEnforced,
    ) {
        WholeNumberInput(
            value = size.value.points,
            range = range,
            onValueChange = { points -> onChange(FontSize(points)) },
            enabled = !size.isEnforced,
        )
    }
}

@Composable
private fun InterfaceScaleField(scale: Setting<InterfaceScale>, onChange: (InterfaceScale) -> Unit) {
    val texts = EngineTexts.settings.appearance.interfaceScale
    val choices = (InterfaceScale.CHOICES + scale.value).distinct()
    val options = choices.sortedBy(InterfaceScale::percent).map { choice -> choice to percentOf(choice) }
    SettingsField(label = texts.label, hint = texts.hint, isEnforced = scale.isEnforced) {
        Select(selected = scale.value, onSelectedChange = onChange, enabled = !scale.isEnforced) {
            options.forEach { [choice, label] -> option(value = choice, label = label) }
        }
    }
}

@Composable
private fun percentOf(scale: InterfaceScale): String {
    val percent = Decimal.of(scale.percent / PERCENT)
    val texts = EngineTexts.settings.appearance.interfaceScale
    val message = texts.percent(percent)
    return message.text()
}
