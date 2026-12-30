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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kide.engine.core.presentation.window.settings.composable.search.Findable
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun SettingsField(
    label: Message,
    modifier: Modifier = Modifier,
    hint: Message? = null,
    isEnforced: Boolean = false,
    control: @Composable () -> Unit,
) {
    val enforced = EngineTexts.settings.enforced
    val description = enforced.takeIf { isEnforced } ?: hint
    Findable(label = label, modifier = modifier) {
        Field(isDisabled = isEnforced) {
            FieldLabel(label.text())
            control()
            description?.let { text -> FieldDescription(text.text()) }
        }
    }
}
