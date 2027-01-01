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

package com.davils.kide.sdk.core.terminal

import com.davils.kide.sdk.core.project.Project

/**
 * The terminals of the open projects, for a plugin with [com.davils.kide.sdk.core.Capabilities.TERMINALS].
 *
 * What a terminal shows stays with the user: a plugin learns when its own command ended and with which code, and
 * nothing else.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public fun interface Terminals {
    /**
     * Opens a terminal in the window of a project and shows it.
     *
     * @param project the project.
     * @param request what the terminal is for.
     * @return the terminal, or `null` if none can be opened, such as without a plugin that offers terminals.
     * @since 1.0.0
     */
    public suspend fun open(project: Project, request: TerminalRequest): OpenedTerminal?
}
