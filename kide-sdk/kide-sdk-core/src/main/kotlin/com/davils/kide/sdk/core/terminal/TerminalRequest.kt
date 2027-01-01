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

/**
 * What a plugin opens a terminal for.
 *
 * Immutable. Its `toString` never shows the command or the folder.
 *
 * @property name the name of the tab, or `null` for the usual one.
 * @property command what is typed into the shell, a single line, or `null` for nothing.
 * @property isStarted whether the command also starts; otherwise the user reads it first and presses Enter.
 * @property folder the folder the shell starts in as the system names it, or `null` for the one of the project.
 * @throws IllegalArgumentException if [command] has control characters, such as a line break.
 * @since 1.0.0
 */
public class TerminalRequest(
    public val name: String? = null,
    public val command: String? = null,
    public val isStarted: Boolean = false,
    public val folder: String? = null,
) {
    init {
        require(command.orEmpty().none(Char::isISOControl)) { "A command is a single line without control characters" }
    }

    /**
     * Shows whether there is a command, never the command.
     *
     * @return the request as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalRequest(hasCommand=${command != null}, isStarted=$isStarted)"
}
