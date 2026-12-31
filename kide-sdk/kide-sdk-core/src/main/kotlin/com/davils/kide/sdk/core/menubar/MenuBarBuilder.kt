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

package com.davils.kide.sdk.core.menubar

import com.davils.kide.sdk.core.menubar.internal.MenuBarLink
import com.davils.kiro.application.addon.navigation.menu.MenuBuilder
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsDsl

/**
 * Describes what a plugin adds to the menu bar, see
 * [menuBar][com.davils.kide.sdk.core.plugin.PluginBuilder.menuBar].
 *
 * @param S the state of the plugin.
 * @since 1.0.0
 */
@DavilsDsl
public class MenuBarBuilder<S : Any> internal constructor(
    private val bar: MenuBuilder,
    private val link: MenuBarLink<S>,
) {
    private val menus: MutableSet<String> = mutableSetOf()

    /**
     * Adds entries to a menu of Kide, after what stands in [section] already.
     *
     * @param section the place.
     * @param block describes the entries.
     * @since 1.0.0
     */
    public fun into(section: MenuBarSection, block: MenuBarEntries<S>.() -> Unit) {
        val described = entriesOf(block)
        val title = Message.of(section.menu)
        bar.group(label = title, id = section.menu) { section(id = section.id, block = described) }
    }

    /**
     * Adds a menu of its own to the bar, between "Navigate" and "Window". It shows while it has an entry.
     *
     * @param id the id of the menu within the plugin, a name in lower case such as `git`.
     * @param title the title of the menu, one word where possible.
     * @param block describes the entries.
     * @throws IllegalArgumentException if the plugin already described a menu with this id.
     * @since 1.0.0
     */
    public fun menu(id: String, title: Message, block: MenuBarEntries<S>.() -> Unit) {
        require(menus.add(id)) { "A plugin describes the menu $id once" }
        val described = entriesOf(block)
        val name = link.idOf(id)
        bar.section(id = MenuBarSection.MENUS) { group(label = title, id = name, block = described) }
    }

    private fun entriesOf(block: MenuBarEntries<S>.() -> Unit): MenuBuilder.() -> Unit {
        val shared = link
        return { MenuBarEntries(menu = this, link = shared).block() }
    }
}
