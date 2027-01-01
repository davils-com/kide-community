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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.accordion.Accordion
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.icons.lucide.Trash
import com.davils.kide.sdk.core.settings.SettingsField as PluginField

@Composable
internal fun <T, I : Any> ItemsInput(
    field: PluginField.Items<T, I>,
    settings: T,
    isEnabled: Boolean,
    onChange: Change<T>,
) {
    var opened by remember { mutableStateOf(emptySet<Int>()) }
    val items = field.read(settings)
    val texts = EngineTexts.settings.list
    val unnamed = texts.unnamed.text()
    val onItems: Change<List<I>> = { transform ->
        onChange { found -> field.write(found, transform(field.read(found))) }
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 2f)),
        horizontalAlignment = Alignment.Start,
    ) {
        Accordion(expanded = opened, onExpandedChange = { shown -> opened = shown }) {
            items.forEachIndexed { index, item ->
                val title = field.titleOf(item).ifBlank { unnamed }
                item(
                    value = index,
                    trigger = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                ) {
                    ItemFields(
                        fields = field.fields,
                        item = item,
                        isEnabled = isEnabled,
                        onChange = { transform -> onItems { found -> found.changed(index, transform) } },
                        onRemove = {
                            opened = emptySet()
                            onItems { found -> found.filterIndexed { place, _ -> place != index } }
                        },
                    )
                }
            }
        }
        Button(
            onClick = {
                opened = setOf(items.size)
                onItems { found -> found + field.create(found) }
            },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Sm,
            enabled = isEnabled,
        ) {
            Icon(icon = Lucide.Plus, placement = IconPlacement.Leading)
            Text(field.add.text())
        }
    }
}

@Composable
private fun <I : Any> ItemFields(
    fields: List<PluginField<I>>,
    item: I,
    isEnabled: Boolean,
    onChange: Change<I>,
    onRemove: () -> Unit,
) {
    val texts = EngineTexts.settings.list
    FieldGroup {
        fields.forEach { field ->
            Field(isDisabled = !isEnabled) {
                FieldLabel(field.label.text())
                FieldControl(
                    field = field,
                    settings = item,
                    isEnabled = isEnabled,
                    onChange = onChange,
                )
                field.hint?.let { hint -> FieldDescription(hint.text()) }
            }
        }
        Button(
            onClick = onRemove,
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Sm,
            enabled = isEnabled,
        ) {
            Icon(icon = Lucide.Trash, placement = IconPlacement.Leading)
            Text(texts.remove.text())
        }
    }
}

private fun <I> List<I>.changed(index: Int, transform: (item: I) -> I): List<I> {
    val item = getOrNull(index) ?: return this
    return take(index) + transform(item) + drop(index + 1)
}
