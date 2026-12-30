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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.core.typography.TextSize
import com.davils.kiro.ui.motion.typewriter.TypewriterText
import com.davils.kiro.ui.motion.typewriter.typewriter
import com.davils.kiro.ui.motion.typewriter.typewriterStyle
import kotlin.time.Duration.Companion.milliseconds

private const val WRITING_MILLIS: Int = 650

@Composable
internal fun StepHeading(
    title: Message,
    modifier: Modifier = Modifier,
    size: TextSize = Theme.current.typography.scale.xl4,
) {
    val text = title.text()
    val script = remember(text) { typewriter { type(text) } }
    val style = typewriterStyle()
    TypewriterText(
        script = script,
        modifier = modifier.semantics { heading() },
        style = style.copy(
            textStyle = style.textStyle.copy(fontSize = size.fontSize, lineHeight = size.lineHeight),
            typeDelay = WRITING_MILLIS.milliseconds / text.length.coerceAtLeast(minimumValue = 1),
        ),
    )
}
