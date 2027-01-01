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

package com.davils.kide.engine.core.presentation.window.settings.composable.theme.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.collapsible.Collapsible
import com.davils.kiro.ui.components.collapsible.CollapsibleContent
import com.davils.kiro.ui.components.collapsible.CollapsibleTrigger
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.field.FieldTitle
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.core.color.roles
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import com.davils.kiro.ui.core.scheme.WeakContrast
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.ArrowLeft
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.core.Theme as Look

@Composable
internal fun ThemeEditor(theme: Theme, controller: ThemesController) {
    val texts = EngineTexts.settings.themes.editor
    val scheme = theme.scheme
    val weaknesses = remember(scheme) { scheme.weaknesses() }
    val onChange: (ColorScheme) -> Unit = { next -> controller.change(theme.copy(scheme = next)) }
    Button(onClick = controller::close, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
        Icon(icon = Lucide.ArrowLeft, placement = IconPlacement.Leading)
        Text(texts.back.text())
    }
    NameField(scheme = scheme, onChange = onChange)
    Section(title = texts.base, hint = texts.baseHint, isInitiallyOpen = true) {
        BaseColors(scheme = scheme, weaknesses = weaknesses, onChange = onChange)
    }
    Section(title = texts.terminal, hint = texts.terminalHint) {
        TerminalPalette(scheme = scheme, onChange = onChange)
    }
    Section(title = texts.roles, hint = texts.rolesHint) {
        SingleRoles(scheme = scheme, weaknesses = weaknesses, onChange = onChange)
    }
}

@Composable
private fun NameField(scheme: ColorScheme, onChange: (ColorScheme) -> Unit) {
    val texts = EngineTexts.settings.themes.editor
    var text by remember { mutableStateOf(scheme.name) }
    var typedNames by remember { mutableStateOf(emptySet<String>()) }
    val isValid = ColorScheme.isNameValid(text)
    LaunchedEffect(scheme.name) {
        if (scheme.name !in typedNames) text = scheme.name
        typedNames = typedNames.takeIf { scheme.name in typedNames }.orEmpty()
    }
    Field(isInvalid = !isValid) {
        FieldLabel(texts.name.text())
        Input(
            value = text,
            onValueChange = { typed ->
                text = typed
                typedNames = typedNames + typed
                if (ColorScheme.isNameValid(typed)) onChange(scheme.copy(name = typed))
            },
            isInvalid = !isValid,
        )
    }
}

@Composable
private fun Section(title: Message, hint: Message, isInitiallyOpen: Boolean = false, content: @Composable () -> Unit) {
    var isOpen by remember { mutableStateOf(isInitiallyOpen) }
    Collapsible(expanded = isOpen, onExpandedChange = { isShown -> isOpen = isShown }) {
        CollapsibleTrigger {
            FieldTitle(title.text())
        }
        CollapsibleContent {
            Field {
                FieldDescription(hint.text())
                Column(verticalArrangement = Arrangement.spacedBy(Look.current.spacing(steps = 2f))) { content() }
            }
        }
    }
}

@Composable
private fun BaseColors(
    scheme: ColorScheme,
    weaknesses: List<WeakContrast<ColorRole>>,
    onChange: (ColorScheme) -> Unit,
) {
    BaseColor.entries.forEach { color ->
        ColorField(
            name = color.message.text(),
            color = scheme.colorOf(color),
            isNamed = color in scheme.base,
            onChange = { chosen -> onChange(scheme.copy(base = scheme.base.with(color, chosen))) },
            notes = { ContrastHints(weaknesses = weaknesses, front = color.role) { back -> nameOf(back) } },
        )
    }
}

@Composable
private fun TerminalPalette(scheme: ColorScheme, onChange: (ColorScheme) -> Unit) {
    val colors = remember(scheme) { TerminalColors.of(scheme.colors).named() }
    val weaknesses = remember(scheme) { scheme.terminalWeaknesses() }
    TerminalColor.entries.forEach { color ->
        ColorField(
            name = nameOf(color),
            color = colors.getValue(color),
            isNamed = color in scheme.terminal,
            onChange = { chosen -> onChange(scheme.copy(terminal = scheme.terminal.with(color, chosen))) },
            notes = { ContrastHints(weaknesses = weaknesses, front = color) { back -> nameOf(back) } },
        )
    }
}

@Composable
private fun SingleRoles(
    scheme: ColorScheme,
    weaknesses: List<WeakContrast<ColorRole>>,
    onChange: (ColorScheme) -> Unit,
) {
    val colors = remember(scheme) { scheme.colors.roles() }
    ColorRole.entries.forEach { role ->
        ColorField(
            name = role.path,
            color = colors.getValue(role),
            isNamed = role in scheme.roles,
            onChange = { chosen -> onChange(scheme.copy(roles = scheme.roles.with(role, chosen))) },
            isAlphaAllowed = true,
            notes = { ContrastHints(weaknesses = weaknesses, front = role) { back -> nameOf(back) } },
        )
    }
}
