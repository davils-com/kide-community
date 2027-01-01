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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.session.SessionStatus
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kiro.platform.terminal.process.ProcessProblem
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun SessionNote(pane: TerminalPane) {
    val state by pane.session.state.collectAsState()
    val text = noteOf(state.status) ?: return
    val row = Modifier.fillMaxWidth().background(Theme.current.colors.surface.raised)
    Row(
        modifier = row.padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, modifier = Modifier.weight(1f))
        Button(onClick = { pane.wish(PaneWish.Restart) }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
            Text(TerminalTexts.action.restart.text())
        }
    }
}

@Composable
private fun noteOf(status: SessionStatus): String? {
    val texts = TerminalTexts.note
    return when (status) {
        SessionStatus.Waiting -> null
        SessionStatus.Running -> null
        is SessionStatus.Ended -> texts.ended(status.code.toLong()).text()
        is SessionStatus.Failed -> problemOf(status.problem)
    }
}

@Composable
private fun problemOf(problem: ProcessProblem): String {
    val texts = TerminalTexts.note
    return when (problem) {
        ProcessProblem.NoTerminal -> texts.noTerminal.text()
        ProcessProblem.NoProgram -> texts.noProgram.text()
        ProcessProblem.NoFolder -> texts.noFolder.text()
        ProcessProblem.Refused -> texts.refused.text()
    }
}
