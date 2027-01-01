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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.terminal.mode.LinkMode
import com.davils.kide.plugin.terminal.mode.MarkMode
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun PaneSigns(pane: TerminalPane, isShared: Boolean, modifier: Modifier) {
    val texts = TerminalTexts.sign
    val mode = when (pane.mode) {
        null -> null
        is LinkMode -> texts.links
        is MarkMode -> texts.marking
    }
    val recording = texts.recording.takeIf { pane.session.recorder.isRunning }
    val signs = listOfNotNull(mode, texts.locked.takeIf { pane.isLocked }, texts.shared.takeIf { isShared }, recording)
    val back = Theme.current.colors.surface.raised
    Row(modifier = modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        signs.forEach { sign ->
            Text(
                text = sign.text(),
                modifier = Modifier.background(back).padding(horizontal = 8.dp, vertical = 2.dp),
                maxLines = 1,
            )
        }
    }
}
