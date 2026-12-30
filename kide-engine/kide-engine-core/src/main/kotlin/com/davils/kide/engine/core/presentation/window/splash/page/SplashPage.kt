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

package com.davils.kide.engine.core.presentation.window.splash.page

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.presentation.window.splash.composable.phoenix.PhoenixBackdrop
import com.davils.kide.engine.core.presentation.window.splash.composable.splashPageStyle
import com.davils.kide.engine.core.presentation.window.splash.controller.SplashController
import com.davils.kide.engine.core.resources.Res
import com.davils.kide.engine.core.resources.phoenix
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.window.splash.split.SplitSplash
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun SplashPage(controller: SplashController) {
    val state by controller.state.collectAsState()
    val logo = painterResource(Res.drawable.phoenix)
    val copyright = EngineTexts.splash.copyright(year = Product.COPYRIGHT_YEAR, vendor = Product.VENDOR)
    SplitSplash(
        splash = state.splash.copy(copyright = copyright.text()),
        onClose = controller::close,
        style = splashPageStyle(),
        logo = { slot -> Image(painter = logo, contentDescription = state.splash.name, modifier = slot) },
        background = { slot -> PhoenixBackdrop(progress = state.progress, modifier = slot) },
    )
}
