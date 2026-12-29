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

package com.davils.kide.engine.core.presentation.settings.controller.plugin

import com.davils.kide.engine.core.data.repository.plugin.PluginSettingsRepository
import com.davils.kide.sdk.core.settings.SettingsField
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

internal class PluginSettingsController<T>(
    private val repository: PluginSettingsRepository<T>,
    scope: CoroutineScope,
) : Controller<PluginSettingsState<T>>(
    initial = PluginSettingsState(settings = repository.current(), enforced = repository.enforced()),
) {
    private val changes: Channel<(T) -> T> = Channel(Channel.UNLIMITED)

    val title: Message get() = repository.title

    val icon: PluginIcon? get() = repository.icon

    val fields: List<SettingsField<T>> get() = repository.fields

    init {
        val _ = scope.launch { repository.changes.collect { refresh() } }
        val _ = scope.launch { save() }
    }

    fun change(transform: (settings: T) -> T) {
        update { state -> state.copy(settings = transform(state.settings), pending = state.pending + 1) }
        val _ = changes.trySend(transform)
    }

    private suspend fun save() {
        for (change in changes) {
            val isSaved = repository.change(change)
            update { state -> state.copy(pending = state.pending - 1, isFailed = !isSaved) }
            refresh()
        }
    }

    private fun refresh() {
        update { state ->
            val saved = state.copy(settings = repository.current(), enforced = repository.enforced())
            saved.takeIf { state.pending == 0 && !state.isFailed } ?: state
        }
    }
}
