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

package com.davils.kide.engine.core.presentation.window.settings.controller.plugin

import com.davils.kide.engine.core.domain.usecase.plugin.ChangePluginSettings
import com.davils.kide.engine.core.domain.usecase.plugin.ChangePluginSettingsInput
import com.davils.kide.engine.core.domain.usecase.plugin.WatchPluginSettings
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke
import kotlinx.coroutines.channels.Channel

internal class PluginSettingsController<T>(
    private val watchSettings: WatchPluginSettings<T>,
    private val changeSettings: ChangePluginSettings<T>,
) : StatefulController<PluginSettingsState<T>>(initial = PluginSettingsState(watchSettings().current())) {
    private val changes: Channel<ChangePluginSettingsInput<T>> = Channel(Channel.UNLIMITED)

    override suspend fun onStart() {
        launch { save() }
        observe(watchSettings().changes) { state, page -> state.copy(page = page).takeIf { state.isSettled } ?: state }
    }

    fun change(field: String, transform: (settings: T) -> T) {
        update { state ->
            val page = state.page
            state.copy(page = page.copy(values = transform(page.values)), pending = state.pending + 1)
        }
        val _ = changes.trySend(ChangePluginSettingsInput(field = field, change = transform))
    }

    private suspend fun save() {
        for (change in changes) {
            val isSaved = changeSettings(change)
            update { state -> state.copy(pending = state.pending - 1, isFailed = !isSaved) }
            val page = watchSettings().current()
            val _ = updateIf({ state -> state.isSettled }) { state -> state.copy(page = page) }
        }
    }
}
