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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

private const val EDGE: Float = 8f

@Composable
internal fun PageColumn(
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = Theme.current.spacing
    val edge = EDGE.takeIf { LocalIsFramed.current } ?: 0f
    Column(
        modifier = modifier.then(pageFrame()).padding(vertical = spacing(steps = edge)),
        verticalArrangement = Arrangement.spacedBy(spacing(steps = 6f)),
        horizontalAlignment = alignment,
        content = content,
    )
}
