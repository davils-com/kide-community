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

package com.davils.kide.engine.core.splash

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.ENGINE_NAME
import com.davils.kide.engine.core.phoenix
import com.davils.kide.engine.core.splash.phoenix.PhoenixBackdrop
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.ui.window.splash.split.SplitSplash

@Composable
internal fun SplashContent(start: SplashStart) {
    val splash = start.splash
    SplitSplash(
        splash = splash,
        onClose = start.onClose,
        style = engineSplashStyle(),
        logo = { slot -> Image(painter = phoenix(), contentDescription = ENGINE_NAME, modifier = slot) },
        background = { slot -> PhoenixBackdrop(progress = splash.fraction ?: 1f, modifier = slot) },
    )
}
