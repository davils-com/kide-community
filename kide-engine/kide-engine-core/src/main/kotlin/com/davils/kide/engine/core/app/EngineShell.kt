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
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.engine.core.presentation.window.project.ProjectShell
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.SettingsShell
import com.davils.kiro.application.addon.navigation.shell.PlainShell
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.ShellScope

internal object EngineShell : Shell {
    private val plain: Shell = PlainShell()
    private val shells: Map<String, Shell> = mapOf(SETTINGS_WINDOW to SettingsShell, PROJECT_WINDOW to ProjectShell)

    @Composable
    override fun ShellScope.Content() {
        val shell = shells[window.kind.id] ?: plain
        val scope = this
        with(shell) { scope.Content() }
    }

    override fun toString(): String = "EngineShell"
}
