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
import com.davils.kiro.ui.components.numberinput.NumberInput
import com.davils.kiro.ui.components.numberinput.NumberScale
import kotlin.math.roundToInt

@Composable
internal fun WholeNumberInput(
    value: Int?,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
) {
    NumberInput(
        value = value?.toDouble(),
        onValueChange = { number -> number?.let { found -> onValueChange(found.roundToInt()) } },
        modifier = modifier,
        scale = NumberScale(range = range.first.toDouble()..range.last.toDouble()),
        placeholder = placeholder,
        enabled = enabled,
    )
}
