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

package com.davils.kide.plugin.mail.presentation.contact

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.presentation.composable.IconAction
import com.davils.kide.plugin.mail.presentation.composable.LabeledField
import com.davils.kide.plugin.mail.presentation.composable.ProblemAlert
import com.davils.kide.plugin.mail.presentation.composable.TextAction
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemSize
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.ArrowLeft
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun ContactsPage(contacts: Contacts, onBack: () -> Unit) {
    val state by contacts.state.collectAsState()
    ScrollArea(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconAction(
                label = MailTexts.contacts.back,
                icon = Lucide.ArrowLeft,
                onClick = onBack,
                isLabelled = true,
            )
            ProblemAlert(state.problem)
            ContactForm(state, contacts)
            LabeledField(MailTexts.contacts.search) { Input(value = state.query, onValueChange = contacts::search) }
            if (state.found.isEmpty()) Text(MailTexts.contacts.empty.text())
            state.found.forEach { person -> ContactRow(person, contacts) }
        }
    }
}

@Composable
private fun ContactForm(state: ContactsState, contacts: Contacts) {
    LabeledField(MailTexts.contacts.name) { Input(value = state.name, onValueChange = contacts::name) }
    LabeledField(MailTexts.contacts.address) { Input(value = state.address, onValueChange = contacts::address) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextAction(
            label = MailTexts.contacts.add.takeIf { state.former == null } ?: MailTexts.contacts.save,
            onClick = contacts::save,
            isEnabled = state.address.isNotBlank(),
            variant = ButtonVariant.Default,
        )
        if (state.former != null) TextAction(label = MailTexts.cancel, onClick = contacts::clear)
    }
}

@Composable
private fun ContactRow(person: Person, contacts: Contacts) {
    Item(variant = ItemVariant.Outline, size = ItemSize.Sm) {
        ItemContent {
            ItemTitle(person.label)
            if (person.label != person.address) ItemDescription(person.address)
        }
        TextAction(label = MailTexts.contacts.edit, onClick = { contacts.edit(person) })
        TextAction(
            label = MailTexts.contacts.remove,
            onClick = { contacts.remove(person) },
            variant = ButtonVariant.Ghost,
        )
    }
}
