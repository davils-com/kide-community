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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.log.LogKeeping
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kide.engine.core.presentation.composable.slot.rememberPageLink
import com.davils.kide.engine.core.presentation.window.settings.composable.form.PluginSections
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsField
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsForm
import com.davils.kide.engine.core.presentation.window.settings.composable.form.WholeNumberInput
import com.davils.kide.engine.core.presentation.window.settings.controller.log.LogController
import com.davils.kide.engine.core.presentation.window.settings.slot.PluginLogPage
import com.davils.kide.engine.core.presentation.window.settings.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.copyfield.CopyField
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun LogPage(controller: LogController) {
    val state by controller.state.collectAsState()
    val link = rememberPageLink(controller, ::sharedOf)
    val texts = EngineTexts.settings.log
    (val verbosity, val keeping, val isReadable) = state.protocol
    SettingsForm(title = texts.title, isFailed = state.isFailed) {
        if (!isReadable) Notice(texts.unreadable)
        VerbosityField(verbosity = verbosity, onChange = controller::record)
        if (keeping == null) Notice(texts.unsaved)
        keeping?.let { keeping -> KeepingFields(keeping = keeping, controller = controller) }
        PluginSections(Slots.Log.Section) { access ->
            PluginLogPage(link = link, access = access, controller = controller)
        }
    }
}

@Composable
private fun VerbosityField(verbosity: Setting<LogVerbosity>, onChange: (LogVerbosity) -> Unit) {
    val texts = EngineTexts.settings.log.level
    val options = LogVerbosity.entries.map { entry -> entry to nameOf(entry).text() }
    SettingsField(label = texts.label, hint = texts.hint, isEnforced = verbosity.isEnforced) {
        Select(selected = verbosity.value, onSelectedChange = onChange, enabled = !verbosity.isEnforced) {
            options.forEach { [entry, label] -> option(value = entry, label = label) }
        }
    }
}

@Composable
private fun KeepingFields(keeping: LogKeeping, controller: LogController) {
    val texts = EngineTexts.settings.log
    LimitField(
        label = texts.days.label,
        hint = texts.days.hint,
        limit = keeping.days,
        range = LogKeeping.DAYS,
        onChange = controller::keepFor,
    )
    LimitField(
        label = texts.size.label,
        hint = texts.size.hint,
        limit = keeping.mebibytes,
        range = LogKeeping.MEBIBYTES,
        onChange = controller::keepAtMost,
    )
    SettingsField(label = texts.location) { CopyField(keeping.location) }
}

@Composable
private fun LimitField(label: Message, hint: Message, limit: Setting<Int?>, range: IntRange, onChange: (Int) -> Unit) {
    val unlimited = EngineTexts.settings.log.unlimited
    SettingsField(label = label, hint = hint, isEnforced = limit.isEnforced) {
        WholeNumberInput(
            value = limit.value,
            range = range,
            onValueChange = onChange,
            placeholder = unlimited.text(),
            enabled = !limit.isEnforced,
        )
    }
}

@Composable
private fun Notice(message: Message) {
    Alert(icon = Lucide.Info) { AlertDescription(message.text()) }
}

private fun nameOf(verbosity: LogVerbosity): Message {
    val texts = EngineTexts.settings.log.level
    return when (verbosity) {
        LogVerbosity.Off -> texts.off
        LogVerbosity.Error -> texts.error
        LogVerbosity.Warning -> texts.warning
        LogVerbosity.Info -> texts.info
        LogVerbosity.Debug -> texts.debug
        LogVerbosity.Trace -> texts.trace
    }
}
