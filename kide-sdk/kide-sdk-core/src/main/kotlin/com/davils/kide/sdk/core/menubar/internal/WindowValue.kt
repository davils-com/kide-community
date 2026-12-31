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

package com.davils.kide.sdk.core.menubar.internal

import com.davils.kiro.application.core.domain.LiveValue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach

@OptIn(ExperimentalCoroutinesApi::class)
internal class WindowValue<S : Any, V>(
    state: StateFlow<S?>,
    private val initial: V,
    private val find: (state: S) -> Flow<V>,
) : LiveValue<V> {
    private val kept: MutableStateFlow<Result<V>> = MutableStateFlow(Result.success(initial))

    override val changes: Flow<V> by lazy {
        val found = state.flatMapLatest(::valuesOf)
        val told = found.catch { failure ->
            kept.value = Result.failure(failure)
            throw failure
        }
        told.onEach { value -> kept.value = Result.success(value) }
    }

    override fun current(): V {
        val found = kept.value
        return found.getOrThrow()
    }

    override fun toString(): String = "WindowValue(failed=${kept.value.isFailure})"

    private fun valuesOf(state: S?): Flow<V> = flow { state?.let { found -> emitAll(find(found)) } ?: emit(initial) }
}
