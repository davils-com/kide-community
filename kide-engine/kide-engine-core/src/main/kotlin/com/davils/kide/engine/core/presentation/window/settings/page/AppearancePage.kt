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

package com.davils.kide.engine.core.presentation.window.settings.page

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kide.engine.core.presentation.composable.icon
import com.davils.kide.engine.core.presentation.composable.label
import com.davils.kide.engine.core.presentation.composable.slot.rememberPageLink
import com.davils.kide.engine.core.presentation.window.settings.composable.form.PluginSections
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsField
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsForm
import com.davils.kide.engine.core.presentation.window.settings.composable.form.WholeNumberInput
import com.davils.kide.engine.core.presentation.window.settings.composable.search.Findable
import com.davils.kide.engine.core.presentation.window.settings.controller.appearance.AppearanceController
import com.davils.kide.engine.core.presentation.window.settings.slot.PluginAppearancePage
import com.davils.kide.engine.core.presentation.window.settings.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

private const val PERCENT: Double = 100.0

@Composable
internal fun AppearancePage(controller: AppearanceController) {
    val state by controller.state.collectAsState()
    val link = rememberPageLink(controller, ::sharedOf)
    val texts = EngineTexts.settings.appearance
    (val scheme, val fontSize, val interfaceScale) = state.display
    SettingsForm(title = texts.title, isFailed = state.isFailed) {
        ColorSchemeField(scheme = scheme, onChange = controller::recolor)
        FontSizeField(size = fontSize, onChange = controller::resize)
        InterfaceScaleField(scale = interfaceScale, onChange = controller::rescale)
        PluginSections(Slots.Appearance.Section) { access ->
            PluginAppearancePage(link = link, access = access, controller = controller)
        }
        Findable(texts.reset) {
            Field {
                Button(onClick = controller::ask, variant = ButtonVariant.Destructive) { Text(texts.reset.text()) }
                FieldDescription(texts.resetHint.text())
            }
        }
    }
    ResetDialog(isOpen = state.isAsking, controller = controller)
}

@Composable
private fun ResetDialog(isOpen: Boolean, controller: AppearanceController) {
    val texts = EngineTexts.settings.appearance.question
    val cancel = EngineTexts.settings.cancel
    AlertDialog(open = isOpen, onOpenChange = { controller.dismiss() }) {
        AlertDialogHeader {
            AlertDialogTitle(texts.title.text())
            AlertDialogDescription(texts.description.text())
        }
        AlertDialogFooter {
            AlertDialogCancel(onClick = controller::dismiss) { Text(cancel.text()) }
            AlertDialogAction(onClick = controller::restore, variant = ButtonVariant.Destructive) {
                Text(texts.confirm.text())
            }
        }
    }
}

@Composable
private fun ColorSchemeField(scheme: Setting<ColorScheme>, onChange: (ColorScheme) -> Unit) {
    val texts = EngineTexts.settings.appearance.scheme
    val options = ColorScheme.entries.map { entry -> Triple(entry, entry.icon, entry.label) }
    SettingsField(label = texts.label, hint = texts.hint, isEnforced = scheme.isEnforced) {
        SegmentGroup(selected = scheme.value, onSelectedChange = onChange, enabled = !scheme.isEnforced) {
            options.forEach { [option, icon, name] ->
                segment(value = option) {
                    Icon(icon = icon, placement = IconPlacement.Leading)
                    Text(name.text())
                }
            }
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
