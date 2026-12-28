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

package com.davils.kide.engine.core.window

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import com.davils.kide.engine.core.phoenix
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.rememberChromeWindowState

internal val WINDOW_SIZE: DpSize = DpSize(width = 1280.dp, height = 860.dp)

@Composable
internal fun engineWindowOptions(): WindowOptions = WindowOptions(icon = phoenix())

@Composable
internal fun rememberEngineWindowState(): ChromeWindowState =
    rememberChromeWindowState(window = rememberWindowState(size = WINDOW_SIZE))
