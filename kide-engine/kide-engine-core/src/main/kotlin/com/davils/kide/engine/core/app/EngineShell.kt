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

package com.davils.kide.engine.core.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.davils.kide.engine.core.presentation.composable.slot.Contribution
import com.davils.kide.engine.core.presentation.composable.slot.LocalContributions
import com.davils.kide.engine.core.presentation.composable.slot.NoContributions
import com.davils.kide.engine.core.presentation.menubar.WindowCommands
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.project.ProjectShell
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.SettingsShell
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.engine.core.presentation.window.start.StartShell
import com.davils.kiro.application.addon.navigation.shell.PlainShell
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope
import com.davils.kiro.application.core.domain.LiveValue

internal class EngineShell(
    private val commands: WindowCommands? = null,
    private val contributions: () -> LiveValue<List<Contribution<*>>> = { NoContributions },
) : Shell {
    private val plain: Shell = PlainShell()
    private val shells: Map<String, Shell> = mapOf(
        START_WINDOW to StartShell,
        SETTINGS_WINDOW to SettingsShell,
        PROJECT_WINDOW to ProjectShell,
    )

    @Composable
    override fun ShellScope.Content() {
        val shell = shells[window.kind.id] ?: plain
        val scope = this
        val added = remember(contributions) { contributions() }
        CompositionLocalProvider(LocalContributions provides added) { with(shell) { scope.Content() } }
        commands?.Content(window)
    }

    override fun toString(): String = "EngineShell"
}
