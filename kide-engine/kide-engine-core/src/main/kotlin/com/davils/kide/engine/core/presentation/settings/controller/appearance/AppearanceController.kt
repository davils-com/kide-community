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

package com.davils.kide.engine.core.presentation.settings.controller.appearance

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kide.engine.core.domain.usecase.ResetDisplay
import com.davils.kiro.application.core.controller.Controller
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class AppearanceController(
    private val repository: AppearanceRepository,
    private val resetDisplay: ResetDisplay,
    private val scope: CoroutineScope,
) : Controller<AppearanceState>(initial = AppearanceState(repository.current())) {
    init {
        val _ = scope.launch {
            repository.changes.collect { display -> update { state -> state.copy(display = display) } }
        }
    }

    fun resize(size: FontSize) {
        if (size.isAllowed) save { repository.choose(size) }
    }

    fun rescale(scale: InterfaceScale) {
        save { repository.choose(scale) }
    }

    fun reset() {
        save { resetDisplay() }
    }

    private fun save(change: suspend () -> Boolean) {
        val _ = scope.launch {
            val isSaved = change()
            update { state -> state.copy(isFailed = !isSaved) }
        }
    }
}
