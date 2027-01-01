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

package com.davils.kide.plugin.mail.presentation.composer

import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentHashMap

internal class Letters(
    private val actions: ComposerActions,
    private val launch: (suspend () -> Unit) -> Job,
    private val onChange: (account: String) -> Unit,
) {
    private val states: MutableStateFlow<LettersState> = MutableStateFlow(LettersState())

    private val running: MutableMap<String, Job> = ConcurrentHashMap()

    val state: StateFlow<LettersState> = states.asStateFlow()

    val current: Composer?
        get() {
            val shown = states.value
            return shown.current
        }

    fun open(id: String) {
        val composer = Composer(
            id = id,
            actions = actions,
            launch = { block -> val _ = launch(block) },
            onDone = { account, isLeaving ->
                if (isLeaving) drop(id)
                onChange(account)
            },
        )
        running[id] = launch(composer::start)
        states.update { state -> state.copy(open = state.open + composer, shown = id) }
    }

    fun show(id: String?) {
        states.update { state -> state.copy(shown = id) }
    }

    fun showStored(key: MailKey): Boolean {
        val open = state.value.open
        val found = open.firstOrNull { composer -> key == composer.stored }
        found?.let { composer -> show(composer.id) }
        return found != null
    }

    fun close(id: String) {
        val composer = states.value.composerOf(id) ?: return
        val _ = launch {
            val isSaved = composer.save()
            if (isSaved) drop(id)
            if (!isSaved) states.update { state -> state.copy(shown = id, closing = id) }
        }
    }

    fun askDiscard(id: String) {
        val composer = states.value.composerOf(id) ?: return
        if (!composer.state.value.isTouched) return discard(id)
        states.update { state -> state.copy(discarding = id) }
    }

    fun keep() {
        states.update { state -> state.copy(closing = null, discarding = null) }
    }

    fun discard(id: String) {
        val composer = states.value.composerOf(id) ?: return
        drop(id)
        val _ = launch(composer::erase)
    }

    fun drop(id: String) {
        states.update { state ->
            state.copy(
                open = state.open.filterNot { composer -> composer.id == id },
                shown = state.shown.takeUnless { shown -> shown == id },
                closing = null,
                discarding = null,
            )
        }
        running.remove(id)?.cancel()
        val _ = launch { actions.discard(id) }
    }

    suspend fun stop() {
        val left = states.getAndUpdate { LettersState() }
        left.open.forEach { composer ->
            val _ = composer.save()
            actions.discard(composer.id)
        }
    }
}
