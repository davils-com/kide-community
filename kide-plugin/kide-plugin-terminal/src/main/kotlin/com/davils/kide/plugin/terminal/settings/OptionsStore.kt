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

package com.davils.kide.plugin.terminal.settings

import com.davils.konfig.store.Config
import kotlinx.coroutines.flow.StateFlow

internal class OptionsStore(private val config: Config<TerminalOptions>) {
    val options: StateFlow<TerminalOptions> get() = config.value

    suspend fun enlarge(steps: Int) {
        val _ = config.update { options ->
            val size = (options.fontSize + steps).coerceIn(SIZES)
            options.copy(fontSize = size)
        }
    }

    suspend fun resetSize() {
        val _ = config.update { options -> options.copy(fontSize = TerminalOptions().fontSize) }
    }

    override fun toString(): String = "OptionsStore(${config.value.value})"
}
