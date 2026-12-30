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

package com.davils.kide.engine.core.presentation.composable.frame

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun PageHeading(title: Message, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) {
    val size = Theme.current.typography.scale.xl2
    Text(
        text = title.text(),
        modifier = modifier.semantics { heading() },
        style = LocalTextStyle.current.copy(
            fontSize = size.fontSize,
            lineHeight = size.lineHeight,
            fontWeight = FontWeight.SemiBold,
        ),
        maxLines = maxLines,
    )
}
