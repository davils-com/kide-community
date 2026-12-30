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

package com.davils.kide.engine.core.presentation.window.settings.controller.appearance

import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseColorScheme
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseFontSize
import com.davils.kide.engine.core.domain.usecase.appearance.ChooseInterfaceScale
import com.davils.kide.engine.core.domain.usecase.appearance.ResetDisplay
import com.davils.kide.engine.core.domain.usecase.appearance.WatchDisplay
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke

internal class AppearanceController(
    private val watchDisplay: WatchDisplay,
    private val chooseColorScheme: ChooseColorScheme,
    private val chooseFontSize: ChooseFontSize,
    private val chooseInterfaceScale: ChooseInterfaceScale,
    private val resetDisplay: ResetDisplay,
) : StatefulController<AppearanceState>(initial = AppearanceState(watchDisplay().current())) {
    override suspend fun onStart() {
        observe(watchDisplay().changes) { state, display -> state.copy(display = display) }
    }

    fun recolor(scheme: ColorScheme) {
        save { chooseColorScheme(scheme) }
    }

    fun resize(size: FontSize) {
        if (size.isAllowed) save { chooseFontSize(size) }
    }

    fun rescale(scale: InterfaceScale) {
        save { chooseInterfaceScale(scale) }
    }

    fun ask() {
        update { state -> state.copy(isAsking = true) }
    }

    fun dismiss() {
        update { state -> state.copy(isAsking = false) }
    }

    fun restore() {
        dismiss()
        save { resetDisplay() }
    }

    private fun save(change: suspend () -> Boolean) {
        launch {
            val isSaved = change()
            update { state -> state.copy(isFailed = !isSaved) }
        }
    }
}
