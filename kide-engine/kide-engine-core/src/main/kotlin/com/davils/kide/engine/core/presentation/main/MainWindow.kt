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

package com.davils.kide.engine.core.presentation.main

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import com.davils.kide.engine.core.resources.Res
import com.davils.kide.engine.core.resources.phoenix
import com.davils.kiro.application.addon.navigation.window.WindowClosing
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.rememberChromeWindowState
import org.jetbrains.compose.resources.painterResource

internal val MAIN_WINDOW_SIZE: DpSize = DpSize(width = 1280.dp, height = 860.dp)

internal val MainWindow: WindowKind<NoController> = windowKind(id = "main") {
    closing = WindowClosing.All
    start(Home, HomeRoute)
}

@Composable
internal fun mainWindowOptions(): WindowOptions = WindowOptions(icon = painterResource(Res.drawable.phoenix))

@Composable
internal fun rememberMainWindowState(): ChromeWindowState =
    rememberChromeWindowState(window = rememberWindowState(size = MAIN_WINDOW_SIZE))
