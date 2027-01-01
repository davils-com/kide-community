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

import com.davils.kiro.translation.core.message.Message

/**
 * What a plugin adds to all terminals with `terminals { }`.
 *
 * Immutable.
 *
 * @since 1.0.0
 */
public sealed interface TerminalAddition {
    /**
     * Its id, which starts with the id of its plugin.
     *
     * @since 1.0.0
     */
    public val id: String

    /**
     * A program the user can open a terminal with.
     *
     * @property title the name in the list of profiles.
     * @property program the path of the program.
     * @param arguments its arguments.
     * @property folder the folder it starts in as the system names it, or `null` for the one of the project.
     * @since 1.0.0
     */
    public class Profile(
        override val id: String,
        public val title: Message,
        public val program: String,
        arguments: List<String>,
        public val folder: String?,
    ) : TerminalAddition {
        /**
         * Its arguments.
         *
         * @since 1.0.0
         */
        public val arguments: List<String> = buildList { addAll(arguments) }

        override fun toString(): String = "Profile($id)"
    }

    /**
     * A text the user types at once by choosing it from a menu.
     *
     * @property title the name in the menu.
     * @property text the text, a single line.
     * @property isStarted whether it also starts as a command.
     * @since 1.0.0
     */
    public class Snippet(
        override val id: String,
        public val title: Message,
        public val text: String,
        public val isStarted: Boolean,
    ) : TerminalAddition {
        override fun toString(): String = "Snippet($id)"
    }

    /**
     * A kind of text in a terminal the user can open like a link, such as the number of an issue.
     *
     * @property pattern what such a text looks like.
     * @property open opens the text the user chose.
     * @since 1.0.0
     */
    public class Link(
        override val id: String,
        public val pattern: Regex,
        public val open: suspend (text: String) -> Unit,
    ) : TerminalAddition {
        override fun toString(): String = "Link($id)"
    }
}
