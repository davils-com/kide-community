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

import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.warn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

internal class ToolBadge<S : Any>(private val tool: String, private val find: (state: S) -> Flow<Badge?>) {
    private val kept: MutableStateFlow<Badge?> = MutableStateFlow(null)

    val shown: StateFlow<Badge?> = kept.asStateFlow()

    suspend fun follow(state: S, log: Logger) {
        val badges = flow { emitAll(find(state)) }
        val safe = badges.catch { failure ->
            tell(failure, log)
            emit(null)
        }
        safe.collect { badge -> kept.value = badge }
    }

    private fun tell(failure: Throwable, log: Logger) {
        log.warn {
            field(name = "tool", value = tool)
            field(name = "failure", value = failure.javaClass.name)
            "The badge of a tool window failed"
        }
    }
}
