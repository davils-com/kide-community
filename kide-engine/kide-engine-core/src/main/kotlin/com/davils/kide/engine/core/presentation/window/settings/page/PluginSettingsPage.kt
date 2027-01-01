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
import com.davils.kide.engine.core.presentation.composable.PluginImage
import com.davils.kide.engine.core.presentation.window.settings.composable.form.FieldControl
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsField
import com.davils.kide.engine.core.presentation.window.settings.composable.form.SettingsForm
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginSettingsController

@Composable
internal fun <T> PluginSettingsPage(controller: PluginSettingsController<T>) {
    val state by controller.state.collectAsState()
    val page = state.page
    SettingsForm(
        title = page.title,
        isFailed = state.isFailed,
        image = { PluginImage(page.icon) },
    ) {
        page.fields.forEach { field ->
            SettingsField(
                label = field.label,
                hint = field.hint,
                isEnforced = field.name in page.enforced,
            ) {
                FieldControl(
                    field = field,
                    settings = page.values,
                    isEnabled = field.name !in page.enforced,
                    onChange = { transform -> controller.change(field.name, transform) },
                )
            }
        }
    }
}
