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

package com.davils.kide.plugin.terminal.session

import com.davils.kiro.platform.terminal.ProgressState

internal data class SessionState(
    val status: SessionStatus = SessionStatus.Waiting,
    val title: String? = null,
    val folder: String? = null,
    val host: String? = null,
    val progress: ProgressState = ProgressState.None,
    val percent: Int? = null,
) {
    val isRunning: Boolean get() = status == SessionStatus.Running

    val isOver: Boolean get() = status is SessionStatus.Ended || status is SessionStatus.Failed

    val isCleanEnd: Boolean get() = status == SessionStatus.Ended(0)

    override fun toString(): String = "SessionState($status, progress=$progress)"
}
