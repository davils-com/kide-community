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

package com.davils.kide.sdk.core.plugin.internal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

internal class PluginState<S : Any> {
    private val states: MutableStateFlow<S?> = MutableStateFlow(null)
    private var context: PluginContext? = null

    val current: StateFlow<S?> = states.asStateFlow()

    suspend fun open(context: PluginContext, create: suspend () -> S): S {
        this.context = context
        try {
            val created = create()
            states.value = created
            return created
        } finally {
            if (states.value == null) release()
        }
    }

    suspend fun close(stop: suspend (state: S) -> Unit) {
        val found = states.getAndUpdate { null }
        try {
            found?.let { state -> stop(state) }
        } finally {
            release()
        }
    }

    private fun release() {
        context?.close()
        context = null
    }
}
