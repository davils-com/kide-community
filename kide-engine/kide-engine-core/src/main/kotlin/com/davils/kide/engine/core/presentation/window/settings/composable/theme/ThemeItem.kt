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

package com.davils.kide.engine.core.presentation.window.settings.composable.theme

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemActions
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Download
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Pencil
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun ThemeItem(theme: Theme, isShown: Boolean, areOwnAllowed: Boolean, actions: ThemeActions) {
    val texts = EngineTexts.settings.themes
    val name = nameOf(theme)
    Item(variant = ItemVariant.Outline) {
        ItemContent {
            ItemTitle(name)
            ItemDescription(aboutOf(theme))
        }
        ItemActions {
            if (isShown) Badge(variant = BadgeVariant.Secondary) { Text(texts.used.text()) }
            if (theme.isOwn) Action(Lucide.Pencil, texts.edit(name)) { actions.onEdit(theme) }
            Action(Lucide.Copy, texts.copy(name), isEnabled = areOwnAllowed) { actions.onCopy(theme) }
            Action(Lucide.Download, texts.save(name)) { actions.onExport(theme) }
            if (theme.isOwn) Action(Lucide.Trash, texts.remove(name)) { actions.onRemove(theme) }
        }
    }
}

@Composable
private fun Action(icon: IconGraphic, label: Message, isEnabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm, enabled = isEnabled) {
        Icon(icon = icon, contentDescription = label.text())
    }
}
