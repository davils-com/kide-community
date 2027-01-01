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

package com.davils.kide.plugin.terminal.window.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.plugin.terminal.watch.clockOf
import com.davils.kiro.platform.terminal.frame.TerminalCommand
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.DurationUnit

@Composable
internal fun CommandNote(command: TerminalCommand, modifier: Modifier) {
    val spoken = modifier.semantics { liveRegion = LiveRegionMode.Polite }
    val back = spoken.background(Theme.current.colors.surface.raised)
    val name = command.text?.substringBefore('\n')
    val parts = listOfNotNull(name, endOf(command))
    Text(
        text = parts.joinToString(separator = " · "),
        modifier = back.padding(horizontal = 8.dp, vertical = 2.dp),
        maxLines = 1,
    )
}

@Composable
private fun endOf(command: TerminalCommand): String {
    val texts = TerminalTexts.command
    val duration = command.duration ?: return texts.running.text()
    val code = command.exitCode ?: 0
    val time = timeOf(duration)
    val message = texts.done(time).takeIf { code == 0 } ?: texts.failed(code = code.toLong(), time = time)
    return message.text()
}

@Composable
private fun timeOf(duration: Duration): String {
    val seconds = duration.toDouble(DurationUnit.SECONDS)
    if (duration < 1.minutes) return TerminalTexts.command.seconds(Decimal.of(seconds)).text()
    return clockOf(duration)
}
