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

package com.davils.kide.engine.core.presentation.window.settings.composable.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.PluginStatus
import com.davils.kide.engine.core.presentation.composable.PluginImage
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemActions
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemContentScope
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemMedia
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Trash

@Composable
internal fun PluginItem(plugin: InstalledPlugin, controller: PluginsController, isEnabled: Boolean) {
    val texts = EngineTexts.settings.plugins
    val switch = texts.enable(plugin.name).text()
    Item(variant = ItemVariant.Outline) {
        ItemMedia { PluginImage(plugin.icon) }
        ItemContent {
            ItemTitle(plugin.name)
            ItemDescription(aboutOf(plugin))
            plugin.refusal?.let { refusal -> ItemReason(textOf(refusal)) }
            if (plugin.isRestartNeeded) ItemReason(texts.restart.text())
        }
        ItemActions {
            StatusBadge(plugin.status)
            Switch(
                checked = plugin.isEnabled,
                onCheckedChange = { isChecked -> controller.enable(plugin, isChecked) },
                modifier = Modifier.semantics { contentDescription = switch },
                enabled = isEnabled,
            )
            Button(
                onClick = { controller.leave(plugin) },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.IconSm,
                enabled = isEnabled,
            ) {
                Icon(icon = Lucide.Trash, contentDescription = texts.remove(plugin.name).text())
            }
        }
    }
}

@Composable
private fun ItemContentScope.ItemReason(text: String) {
    Text(text = text, style = style.descriptionStyle, color = style.descriptionColor)
}

@Composable
private fun StatusBadge(status: PluginStatus) {
    val texts = EngineTexts.settings.plugins.status
    when (status) {
        PluginStatus.Running, PluginStatus.Disabled -> Unit
        PluginStatus.Waiting -> Badge(variant = BadgeVariant.Secondary) { Text(texts.waiting.text()) }
        PluginStatus.Failed -> Badge(variant = BadgeVariant.Destructive) { Text(texts.failed.text()) }
    }
}

@Composable
private fun aboutOf(plugin: InstalledPlugin): String {
    val texts = EngineTexts.settings.plugins
    val publisher = plugin.publisher?.name ?: texts.unsigned.text()
    val message = texts.about(publisher = publisher, version = plugin.version)
    return message.text()
}
