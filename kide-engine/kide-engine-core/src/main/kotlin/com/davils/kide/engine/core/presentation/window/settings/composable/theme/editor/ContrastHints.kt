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

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.scheme.WeakContrast
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun <C : Any> ContrastHints(weaknesses: List<WeakContrast<C>>, front: C, name: @Composable (C) -> String) {
    val found = weaknesses.filter { weakness -> weakness.front == front }
    val sorted = found.sortedBy { weakness -> weakness.contrast }
    sorted.forEach { weakness -> ContrastHint(weakness = weakness, back = name(weakness.back)) }
}

@Composable
private fun ContrastHint(weakness: WeakContrast<*>, back: String) {
    val look = Theme.current
    val message = EngineTexts.settings.themes.editor.weak(
        color = back,
        contrast = Decimal.of(weakness.contrast.toDouble()),
        required = Decimal.of(weakness.required.toDouble()),
    )
    Text(text = message.text(), style = smallText(), color = look.colors.status.warning.content)
}
