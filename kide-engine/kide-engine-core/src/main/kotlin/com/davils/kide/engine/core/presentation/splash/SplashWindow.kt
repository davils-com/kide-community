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

package com.davils.kide.engine.core.presentation.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.splash.controller.SplashController
import com.davils.kide.engine.core.presentation.splash.page.SplashPage
import com.davils.kide.engine.core.resources.Res
import com.davils.kide.engine.core.resources.phoenix
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.ui.window.splash.SplashWindowStyle
import org.jetbrains.compose.resources.painterResource
import com.davils.kiro.ui.window.splash.splashWindowStyle as themedWindowStyle

internal val SPLASH_WINDOW_SIZE: DpSize = DpSize(width = 640.dp, height = 400.dp)

@Composable
internal fun SplashWindow(start: SplashStart) {
    val controller = remember { SplashController(splash = start.splash, onClose = start.onClose) }
    SideEffect { controller.follow(start.splash) }
    SplashPage(controller)
}

@Composable
internal fun splashWindowIcon(): Painter = painterResource(Res.drawable.phoenix)

@Composable
@ReadOnlyComposable
internal fun splashWindowStyle(): SplashWindowStyle = themedWindowStyle().copy(size = SPLASH_WINDOW_SIZE)
