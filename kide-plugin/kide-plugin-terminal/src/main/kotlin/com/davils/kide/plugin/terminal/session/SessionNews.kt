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

import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.process.host.HostFacts

internal fun SessionState.after(event: TerminalEvent, facts: HostFacts): SessionState = when (event) {
    is TerminalEvent.Title -> copy(title = event.text.takeIf(String::isNotBlank))

    is TerminalEvent.Folder -> moved(event, facts.isHere(event.host))

    is TerminalEvent.Progress -> copy(progress = event.state, percent = event.percent)

    TerminalEvent.Bell,
    is TerminalEvent.Clipboard,
    is TerminalEvent.CommandEnded,
    is TerminalEvent.CommandStarted,
    is TerminalEvent.Notification,
    is TerminalEvent.Pointer,
    -> this
}

private fun SessionState.moved(event: TerminalEvent.Folder, isHere: Boolean): SessionState =
    copy(folder = event.path.takeIf { isHere } ?: folder, host = event.host.takeUnless { isHere })
