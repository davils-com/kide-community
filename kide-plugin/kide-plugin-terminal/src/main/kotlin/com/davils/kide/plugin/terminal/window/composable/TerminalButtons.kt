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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.profile.ProfileChoice
import com.davils.kide.plugin.terminal.profile.Profiles
import com.davils.kide.plugin.terminal.profile.composable.label
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.sdk.core.project.currentProject
import com.davils.kide.sdk.core.service.currentService
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus
import kotlinx.coroutines.launch

@Composable
internal fun TerminalButtons() {
    if (currentProject() == null) return
    val board = currentService<TerminalBoard>()
    val profiles = currentService<Profiles>()
    val scope = rememberCoroutineScope()
    var isOpen by remember { mutableStateOf(false) }
    var choices by remember { mutableStateOf(emptyList<ProfileChoice>()) }
    LaunchedEffect(isOpen) { choices = profiles.choices() }
    val texts = TerminalTexts.action
    val labels = choices.associateWith { choice -> choice.label() }
    Button(
        onClick = { scope.launch { board.open() } },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconXs,
    ) { Icon(icon = Lucide.Plus, contentDescription = texts.open.text()) }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { isOpen = it },
        trigger = {
            Button(onClick = { isOpen = !isOpen }, variant = ButtonVariant.Ghost, size = ButtonSize.IconXs) {
                Icon(icon = Lucide.ChevronDown, contentDescription = texts.openWith.text())
            }
        },
    ) {
        labels.forEach { [choice, label] ->
            item(label = label, onClick = { scope.launch { board.open(choice) } }, key = choice.id)
        }
    }
}
