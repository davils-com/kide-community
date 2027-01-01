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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun FontInput(font: String, isFixedWidth: Boolean, isEnabled: Boolean, onChange: (font: String) -> Unit) {
    val installed by produceState(emptyList(), isFixedWidth) { value = InstalledFonts.names(isFixedWidth) }
    val texts = EngineTexts.settings.font
    val usual = texts.usual.text()
    val names = listOf("") + (installed + font).filter(String::isNotBlank)
    Combobox(
        items = names.distinct(),
        selected = font,
        onSelectedChange = onChange,
        label = { name -> name.ifBlank { usual } },
        enabled = isEnabled,
    )
}
