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

package com.davils.kide.engine.core.presentation.window.settings.composable.form

import androidx.compose.runtime.Composable
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.core.translation.text
import com.davils.kide.sdk.core.settings.SettingsField as PluginField

@Composable
internal fun <T> FieldControl(field: PluginField<T>, settings: T, isEnabled: Boolean, onChange: Change<T>) {
    when (field) {
        is PluginField.Text -> {
            Input(
                value = field.read(settings),
                onValueChange = { text -> onChange { found -> field.write(found, text) } },
                enabled = isEnabled,
            )
        }

        is PluginField.Number -> {
            WholeNumberInput(
                value = field.read(settings),
                range = field.range,
                onValueChange = { number -> onChange { found -> field.write(found, number) } },
                enabled = isEnabled,
            )
        }

        is PluginField.Toggle -> {
            Switch(
                checked = field.read(settings),
                onCheckedChange = { isOn -> onChange { found -> field.write(found, isOn) } },
                enabled = isEnabled,
            )
        }

        is PluginField.Lines -> {
            LinesInput(lines = field.read(settings), isEnabled = isEnabled) { lines ->
                onChange { found -> field.write(found, lines) }
            }
        }

        is PluginField.Font -> {
            FontInput(font = field.read(settings), isFixedWidth = field.isFixedWidth, isEnabled = isEnabled) { font ->
                onChange { found -> field.write(found, font) }
            }
        }

        is PluginField.Color -> {
            ColorInput(label = field.label.text(), color = field.read(settings), isEnabled = isEnabled) { color ->
                onChange { found -> field.write(found, color) }
            }
        }

        is PluginField.Choice<T, *> -> {
            Choice(
                field = field,
                settings = settings,
                isEnabled = isEnabled,
                onChange = onChange,
            )
        }

        is PluginField.Items<T, *> -> {
            ItemsInput(
                field = field,
                settings = settings,
                isEnabled = isEnabled,
                onChange = onChange,
            )
        }
    }
}

@Composable
private fun <T, V : Any> Choice(
    field: PluginField.Choice<T, V>,
    settings: T,
    isEnabled: Boolean,
    onChange: Change<T>,
) {
    val options = field.options.map { option -> option.value to option.label.text() }
    Select(
        selected = field.read(settings),
        onSelectedChange = { value -> onChange { found -> field.write(found, value) } },
        enabled = isEnabled,
    ) {
        options.forEach { (value, label) -> option(value = value, label = label) }
    }
}
