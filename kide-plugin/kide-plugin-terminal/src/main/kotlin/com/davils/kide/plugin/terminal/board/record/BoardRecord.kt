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

package com.davils.kide.plugin.terminal.board.record

import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import kotlinx.serialization.Serializable

internal val boardDefinition: ConfigDefinition<BoardRecord> = configuration(id = "terminals")

@Serializable
internal data class BoardRecord(
    val terminals: List<TerminalRecord> = emptyList(),
    val areas: List<AreaRecord> = emptyList(),
    val layouts: List<LayoutRecord> = emptyList(),
) {
    override fun toString(): String = "BoardRecord(terminals=${terminals.size})"
}
