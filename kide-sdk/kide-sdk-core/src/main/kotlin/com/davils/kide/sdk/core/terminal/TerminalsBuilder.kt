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

import com.davils.kide.sdk.core.service.Services
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsDsl

private val ID: Regex = Regex("[a-z][a-z0-9-]*")

/**
 * Describes what a plugin adds to all terminals, or the terminals it offers.
 *
 * Not thread-safe; for use inside `terminals { }` only.
 *
 * @param S the state of the plugin.
 * @since 1.0.0
 */
@DavilsDsl
public class TerminalsBuilder<S : Any> internal constructor(
    private val owner: String,
    private val state: () -> S?,
) {
    private val added: MutableList<TerminalAddition> = mutableListOf()

    internal val additions: List<TerminalAddition> get() = added.toList()

    internal var offer: ((services: Services) -> Terminals)? = null
        private set

    /**
     * Adds a program the user can open a terminal with, such as a console of a database.
     *
     * @param id a name in lower case, unique within the plugin.
     * @param title the name in the list of profiles.
     * @param program the path of the program.
     * @param arguments its arguments.
     * @param folder the folder it starts in as the system names it, or `null` for the one of the project.
     * @throws IllegalArgumentException if [id] is taken or no such name, or [program] is blank.
     * @since 1.0.0
     */
    public fun profile(
        id: String,
        title: Message,
        program: String,
        arguments: List<String> = emptyList(),
        folder: String? = null,
    ) {
        require(program.isNotBlank()) { "A profile names its program" }
        val profile = TerminalAddition.Profile(
            id = idOf(id),
            title = title,
            program = program,
            arguments = arguments,
            folder = folder,
        )
        add(profile)
    }

    /**
     * Adds a text the user types at once by choosing it from a menu.
     *
     * @param id a name in lower case, unique within the plugin.
     * @param title the name in the menu.
     * @param text the text, a single line.
     * @param isStarted whether it also starts as a command.
     * @throws IllegalArgumentException if [id] is taken or no such name, or [text] has control characters.
     * @since 1.0.0
     */
    public fun snippet(id: String, title: Message, text: String, isStarted: Boolean = false) {
        require(text.none(Char::isISOControl)) { "A snippet is a single line without control characters" }
        add(TerminalAddition.Snippet(id = idOf(id), title = title, text = text, isStarted = isStarted))
    }

    /**
     * Makes a kind of text in every terminal open like a link, such as the number of an issue. Programs write these
     * texts, so [open] must not trust them.
     *
     * @param id a name in lower case, unique within the plugin.
     * @param pattern what such a text looks like; a pattern that takes too long finds nothing.
     * @param open opens the text the user chose.
     * @throws IllegalArgumentException if [id] is taken or no such name.
     * @since 1.0.0
     */
    public fun link(id: String, pattern: Regex, open: suspend (state: S, text: String) -> Unit) {
        val link = TerminalAddition.Link(id = idOf(id), pattern = pattern) { text ->
            state()?.let { found -> open(found, text) }
        }
        add(link)
    }

    /**
     * Offers the terminals themselves to the other plugins; a second plugin that does so is refused. It finds what
     * others add with `service<TerminalAdditions>()`.
     *
     * @param provide returns the terminals from the services of the plugin.
     * @throws IllegalArgumentException if the plugin offers them twice.
     * @since 1.0.0
     */
    public fun offer(provide: (services: Services) -> Terminals) {
        require(offer == null) { "A plugin offers the terminals once" }
        offer = provide
    }

    override fun toString(): String = "TerminalsBuilder(additions=${added.size})"

    private fun idOf(id: String): String {
        require(ID.matches(id)) { "The id consists of lower-case letters, digits and hyphens" }
        return "$owner.$id"
    }

    private fun add(addition: TerminalAddition) {
        require(added.none { known -> known.id == addition.id }) { "The plugin already added ${addition.id}" }
        added += addition
    }
}
