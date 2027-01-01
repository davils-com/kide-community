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

package com.davils.kide.plugin.terminal.board

import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.profile.ProfileChoice
import kotlinx.coroutines.Job

internal class BoardTerminal(
    val id: String,
    val profile: ProfileChoice,
    val name: String?,
    val pane: TerminalPane,
    private val follower: Job,
) {
    val shownName: String get() = name ?: pane.session.state.value.title ?: profile.name

    fun named(name: String?): BoardTerminal = BoardTerminal(
        id = id,
        profile = profile,
        name = name?.takeIf(String::isNotBlank),
        pane = pane,
        follower = follower,
    )

    suspend fun close() {
        follower.cancel()
        pane.session.close()
    }

    override fun toString(): String = "BoardTerminal($id)"
}
