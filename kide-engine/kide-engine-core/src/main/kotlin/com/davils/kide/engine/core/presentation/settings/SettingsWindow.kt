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

package com.davils.kide.engine.core.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import com.davils.kide.engine.core.presentation.settings.controller.search.SettingsSearchController
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowOrigin
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.rememberChromeWindowState

internal const val SETTINGS_WINDOW: String = "settings"

internal val SETTINGS_WINDOW_SIZE: DpSize = DpSize(width = 900.dp, height = 640.dp)

internal fun settingsWindow(
    start: Destination<*, *>,
    create: () -> SettingsSearchController,
): WindowKind<SettingsSearchController> = windowKind(id = SETTINGS_WINDOW) {
    instances = WindowInstances.Single
    origin = WindowOrigin.Parent
    memory = WindowMemory.Forget
    start(start)
    controller { _ -> create() }
}

@Composable
internal fun rememberSettingsWindowState(): ChromeWindowState =
    rememberChromeWindowState(window = rememberWindowState(size = SETTINGS_WINDOW_SIZE))
