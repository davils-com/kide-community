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
 * A terminal a plugin opened with [Terminals].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface OpenedTerminal {
    /**
     * Waits for the end of the command of the [TerminalRequest], or of the shell if there was none.
     *
     * @return the exit code, or `null` if it is not known, such as when the user closed the terminal or the shell does
     *   not say when a command ends.
     * @since 1.0.0
     */
    public suspend fun end(): Int?

    /**
     * Closes the terminal and ends what runs in it.
     *
     * @since 1.0.0
     */
    public suspend fun close()
}
