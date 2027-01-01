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

package com.davils.kide.plugin.mail.presentation.composer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.ui.components.autocomplete.Autocomplete
import com.davils.kiro.ui.components.autocomplete.AutocompleteOptions
import com.davils.kiro.ui.components.tagsinput.TagsInputTag

@Composable
internal fun RecipientField(text: String, onTextChange: (String) -> Unit, contacts: List<Person>, isEnabled: Boolean) {
    val recipients = remember(text) { Recipients.of(text) }
    val suggestions = remember(recipients, contacts) { recipients.suggestions(contacts) }
    val options = remember { AutocompleteOptions(isFirstHighlighted = true) }
    val change = { changed: Recipients -> onTextChange(changed.text) }
    val removing = Modifier.onPreviewKeyEvent { event ->
        val isRemoving = event.isPressed(Key.Backspace) && recipients.entry.isEmpty()
        val isHandled = isEnabled && isRemoving && recipients.people.isNotEmpty()
        if (isHandled) change(recipients.without(recipients.people.lastIndex))
        isHandled
    }
    val keys = removing.onKeyEvent { event ->
        val isAdding = isEnabled && event.isPressed(Key.Enter) && recipients.entry.isNotBlank()
        if (isAdding) change(recipients.added(recipients.entry))
        isAdding
    }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Chosen(recipients = recipients, isEnabled = isEnabled, onChange = change)
        Autocomplete(
            value = recipients.entry,
            onValueChange = { entry ->
                val added = entry.takeIf { found -> found in suggestions }?.let(recipients::added)
                change(added ?: recipients.typed(entry))
            },
            suggestions = suggestions,
            modifier = keys.fillMaxWidth(),
            options = options,
            enabled = isEnabled,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chosen(recipients: Recipients, isEnabled: Boolean, onChange: (Recipients) -> Unit) {
    if (recipients.people.isEmpty()) return
    BoxWithConstraints {
        val isShort = maxWidth < SHORT
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            recipients.people.forEachIndexed { index, person ->
                val short = person.name.takeIf { name -> isShort && !name.isNullOrBlank() }
                TagsInputTag(
                    text = short ?: person.written,
                    onRemove = { onChange(recipients.without(index)) },
                    enabled = isEnabled,
                )
            }
        }
    }
}

private fun KeyEvent.isPressed(key: Key): Boolean = type == KeyEventType.KeyDown && this.key == key

private val SHORT: Dp = 280.dp
