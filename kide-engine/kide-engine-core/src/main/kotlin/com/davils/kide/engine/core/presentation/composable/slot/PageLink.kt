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

package com.davils.kide.engine.core.presentation.composable.slot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kiro.application.core.controller.ControllerState
import com.davils.kiro.application.core.controller.StatefulController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class PageLink<S : Any>(initial: S) {
    private val states: MutableStateFlow<S> = MutableStateFlow(initial)
    private val open: MutableStateFlow<Boolean> = MutableStateFlow(true)

    val state: StateFlow<S> = states.asStateFlow()

    fun show(state: S) {
        states.value = state
    }

    fun change(access: PageAccess, action: () -> Unit) {
        access.change { if (open.value) action() }
    }

    fun end() {
        open.value = false
    }
}

@Composable
internal fun <T : ControllerState, S : Any> rememberPageLink(
    controller: StatefulController<T>,
    stateOf: (T) -> S,
): PageLink<S> {
    val link = remember(controller) { PageLink(stateOf(controller.state.value)) }
    LaunchedEffect(link) { controller.state.collect { state -> link.show(stateOf(state)) } }
    DisposableEffect(link) { onDispose(link::end) }
    return link
}
