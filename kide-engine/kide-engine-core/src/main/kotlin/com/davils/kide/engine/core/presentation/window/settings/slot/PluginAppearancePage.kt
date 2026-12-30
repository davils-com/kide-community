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

package com.davils.kide.engine.core.presentation.window.settings.slot

import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.presentation.window.settings.controller.appearance.AppearanceController
import com.davils.kide.engine.core.presentation.window.settings.controller.appearance.AppearanceState
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.appearance.AppearancePage
import com.davils.kide.sdk.core.page.appearance.AppearancePageState
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import kotlinx.coroutines.flow.StateFlow

internal class PluginAppearancePage(
    private val link: PageLink<AppearancePageState>,
    private val access: PageAccess,
    private val controller: AppearanceController,
) : AppearancePage {
    override val state: StateFlow<AppearancePageState> get() = link.state

    override fun recolor(mode: ColorMode) {
        link.change(access) {
            val scheme = controller.state.value.display.scheme
            if (!scheme.isEnforced) controller.recolor(ColorScheme.valueOf(mode.name))
        }
    }

    override fun resize(points: Int) {
        link.change(access) {
            val size = controller.state.value.display.fontSize
            if (!size.isEnforced) controller.resize(FontSize(points))
        }
    }

    override fun rescale(percent: Int) {
        link.change(access) {
            val scale = controller.state.value.display.interfaceScale
            val chosen = InterfaceScale.CHOICES.find { choice -> choice.percent == percent }
            chosen?.takeUnless { scale.isEnforced }?.let(controller::rescale)
        }
    }
}

internal fun sharedOf(state: AppearanceState): AppearancePageState = AppearancePageState(
    colorMode = state.display.scheme.shared { scheme -> ColorMode.valueOf(scheme.name) },
    fontSize = state.display.fontSize.shared(FontSize::points),
    interfaceScale = state.display.interfaceScale.shared(InterfaceScale::percent),
    fontSizes = FontSize.RANGE,
    interfaceScales = InterfaceScale.CHOICES.map(InterfaceScale::percent),
)
