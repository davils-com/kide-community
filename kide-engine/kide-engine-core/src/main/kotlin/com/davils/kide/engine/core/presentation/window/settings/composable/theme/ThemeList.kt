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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.ThemeOverview
import com.davils.kide.engine.core.domain.model.appearance.theme.isShown
import com.davils.kide.engine.core.domain.model.appearance.theme.shown
import com.davils.kide.engine.core.presentation.window.settings.composable.search.Findable
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.icons.lucide.Upload
import com.davils.kiro.ui.core.Theme as Look

@Composable
internal fun ThemeList(overview: ThemeOverview, controller: ThemesController) {
    val texts = EngineTexts.settings.themes
    val files = rememberThemeFiles(controller)
    val copied = rememberCopying(controller)
    val look = Look.current
    val actions = ThemeActions(
        onEdit = controller::edit,
        onCopy = copied,
        onExport = files::save,
        onRemove = controller::remove,
    )
    Findable(texts.available) {
        Field {
            FieldTitle(texts.available.text())
            if (!overview.areOwnAllowed) FieldDescription(texts.locked.text())
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(look.spacing(steps = 2f)),
                verticalArrangement = Arrangement.spacedBy(look.spacing(steps = 2f)),
            ) {
                Button(
                    onClick = { overview.shown(look.isDark)?.let(copied) },
                    variant = ButtonVariant.Outline,
                    enabled = overview.areOwnAllowed,
                ) {
                    Icon(icon = Lucide.Plus, placement = IconPlacement.Leading)
                    Text(texts.create.text())
                }
                Button(onClick = files::open, variant = ButtonVariant.Outline, enabled = overview.areOwnAllowed) {
                    Icon(icon = Lucide.Upload, placement = IconPlacement.Leading)
                    Text(texts.load.text())
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(look.spacing(steps = 2f))) {
                overview.themes.forEach { theme ->
                    key(theme.id) {
                        ThemeItem(
                            theme = theme,
                            isShown = overview.isShown(theme),
                            areOwnAllowed = overview.areOwnAllowed,
                            actions = actions,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberCopying(controller: ThemesController): (Theme) -> Unit {
    val formats = LocalFormats.current
    val texts = EngineTexts.settings.themes
    val names = mapOf(false to texts.light.copied, true to texts.dark.copied)
    return { theme ->
        val own = texts.copied(theme.name).text(formats)
        val plain = names.getValue(theme.isDark)
        val name = plain.text(formats).takeIf { theme.isBuiltIn } ?: own
        controller.create(theme.scheme.copy(name = name.take(ColorScheme.MAX_NAME_LENGTH)))
    }
}
