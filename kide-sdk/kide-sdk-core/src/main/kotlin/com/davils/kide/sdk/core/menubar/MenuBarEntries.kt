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
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuBuilder
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsDsl
import kotlinx.coroutines.flow.Flow

private const val MOST: Int = 20

/**
 * Describes the entries of a plugin in a menu of the bar.
 *
 * An entry that cannot be chosen now is grey and stays where it is. All of them are grey until the plugin runs and
 * gone once it is unloaded. The flows that say how an entry looks are followed while a window shows the bar, for each
 * window on its own; an entry whose flow fails is grey until the plugin is loaded again, and the others stay.
 *
 * @param S the state of the plugin.
 * @since 1.0.0
 */
@DavilsDsl
public class MenuBarEntries<S : Any> internal constructor(
    private val menu: MenuBuilder,
    private val link: MenuBarLink<S>,
    private val isListed: Boolean = false,
) {
    /**
     * Adds an entry that opens a page or a tool window of the plugin, as its entry in the menu at the side of a project
     * does. It is grey in a window without a project.
     *
     * @param destination the page or the tool window.
     * @param title the title of the entry; that of the page when `null`.
     * @param icon the icon.
     * @param badge follows what stands at the entry, such as a count, or `null` for nothing. A flow that fails shows
     *   nothing.
     * @param shortcut the keys that open it, which the user can change.
     * @throws IllegalArgumentException if an entry of a list has a badge.
     * @since 1.0.0
     */
    public fun item(
        destination: Destination<*, *>,
        title: Message? = null,
        icon: IconKey? = null,
        badge: ((state: S) -> Flow<Badge?>)? = null,
        shortcut: Shortcut? = null,
    ) {
        require(badge == null || !isListed) { "An entry of a list has no badge" }
        val followed = badge?.let { find -> link.badgeOf(id = destination.id, find = find) }
        if (title == null) {
            return menu.item(
                destination = destination,
                icon = icon,
                badge = followed,
                shortcut = shortcut,
                isEnabled = { window -> link.enabledIn(window) },
            )
        }
        menu.item(
            destination = destination,
            label = title,
            icon = icon,
            badge = followed,
            shortcut = shortcut,
            isEnabled = { window -> link.enabledIn(window) },
        )
    }

    /**
     * Adds an entry that opens a page with parameters, such as one of several documents. It is grey in a window
     * without a project.
     *
     * @param route the route with its parameters.
     * @param title the title of the entry.
     * @param icon the icon.
     * @since 1.0.0
     */
    public fun item(route: Route, title: Message, icon: IconKey? = null) {
        menu.item(route = route, label = title, icon = icon, isEnabled = { window -> link.enabledIn(window) })
    }

    /**
     * Adds an entry that does something. It runs once at a time in a window. What it throws is contained: Kide tells
     * the user which entry failed, and everything else goes on.
     *
     * @param id the id of the entry within the plugin, a dotted name in lower case such as `commit`; it also names the
     *   entry for the keyboard, so that its keys can be changed.
     * @param title the title of the entry; it ends with an ellipsis where the entry asks for something first.
     * @param icon the icon.
     * @param shortcut the keys that start it.
     * @param needsProject whether the entry is grey in a window without a project.
     * @param isEnabled follows whether the entry can be chosen, or `null` if it always can.
     * @param onSelect does it, with the window and the state of the plugin.
     * @since 1.0.0
     */
    public fun action(
        id: String,
        title: Message,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        needsProject: Boolean = true,
        isEnabled: (MenuBarWindow.(state: S) -> Flow<Boolean>)? = null,
        onSelect: suspend MenuBarWindow.(state: S) -> Unit,
    ) {
        menu.action(
            id = link.idOf(id),
            label = title,
            icon = icon,
            shortcut = shortcut,
            isEnabled = { window -> link.enabledIn(window = window, needsProject = needsProject, find = isEnabled) },
        ) { pages -> link.run(title = title, pages = pages, block = onSelect) }
    }

    /**
     * Adds an entry that is switched on and off and shows a check mark while it is on.
     *
     * @param id the id of the entry within the plugin, as for an [action].
     * @param title the title of the entry, which stays the same whether it is on or off.
     * @param isOn follows whether the entry is on.
     * @param icon the icon.
     * @param shortcut the keys that switch it.
     * @param needsProject whether the entry is grey in a window without a project.
     * @param isEnabled follows whether the entry can be chosen, or `null` if it always can.
     * @param onChange switches it, with whether it should be on now. The mark follows [isOn] and not the choice.
     * @since 1.0.0
     */
    public fun toggle(
        id: String,
        title: Message,
        isOn: MenuBarWindow.(state: S) -> Flow<Boolean>,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        needsProject: Boolean = true,
        isEnabled: (MenuBarWindow.(state: S) -> Flow<Boolean>)? = null,
        onChange: suspend MenuBarWindow.(state: S, isOn: Boolean) -> Unit,
    ) {
        menu.toggle(
            id = link.idOf(id),
            label = title,
            isOn = { window -> link.valueIn(window = window, initial = false, find = isOn) },
            icon = icon,
            shortcut = shortcut,
            isEnabled = { window -> link.enabledIn(window = window, needsProject = needsProject, find = isEnabled) },
        ) { pages, isTurnedOn ->
            link.run(title = title, pages = pages) { state -> onChange(state, isTurnedOn) }
        }
    }

    /**
     * Adds one of several entries of which one is chosen, such as the sorting of a list, and marks it while it is the
     * one.
     *
     * @param id the id of the entry within the plugin, as for an [action].
     * @param title the title of the entry.
     * @param isSelected follows whether this entry is the chosen one.
     * @param icon the icon.
     * @param shortcut the keys that choose it.
     * @param needsProject whether the entry is grey in a window without a project.
     * @param isEnabled follows whether the entry can be chosen, or `null` if it always can.
     * @param onSelect chooses it, also when it is the chosen one already.
     * @since 1.0.0
     */
    public fun choice(
        id: String,
        title: Message,
        isSelected: MenuBarWindow.(state: S) -> Flow<Boolean>,
        icon: IconKey? = null,
        shortcut: Shortcut? = null,
        needsProject: Boolean = true,
        isEnabled: (MenuBarWindow.(state: S) -> Flow<Boolean>)? = null,
        onSelect: suspend MenuBarWindow.(state: S) -> Unit,
    ) {
        menu.choice(
            id = link.idOf(id),
            label = title,
            isSelected = { window -> link.valueIn(window = window, initial = false, find = isSelected) },
            icon = icon,
            shortcut = shortcut,
            isEnabled = { window -> link.enabledIn(window = window, needsProject = needsProject, find = isEnabled) },
        ) { pages -> link.run(title = title, pages = pages, block = onSelect) }
    }

    /**
     * Adds an entry for a shortcut, which does what its keys do and is grey while nothing in the window handles it. Its
     * keys, its title and what it does are described once, where the plugin declares it with
     * [shortcut][com.davils.kide.sdk.core.plugin.PluginBuilder.shortcut] or on one of its pages.
     *
     * @param action the shortcut.
     * @param title the title of the entry; that of the shortcut by default.
     * @param icon the icon.
     * @since 1.0.0
     */
    public fun command(action: ShortcutAction, title: Message = action.title, icon: IconKey? = null) {
        menu.command(action = action, label = title, icon = icon)
    }

    /**
     * Adds a menu within the menu. It shows while it has an entry.
     *
     * @param title the title of the menu.
     * @param icon the icon.
     * @param block describes the entries.
     * @since 1.0.0
     */
    public fun group(title: Message, icon: IconKey? = null, block: MenuBarEntries<S>.() -> Unit) {
        val shared = link
        val isInList = isListed
        menu.group(label = title, icon = icon) {
            MenuBarEntries(menu = this, link = shared, isListed = isInList).block()
        }
    }

    /**
     * Adds a line between two entries. It does not show at the start, at the end and next to another one.
     *
     * @since 1.0.0
     */
    public fun separator() {
        menu.separator()
    }

    /**
     * Adds entries that follow a list, such as one for each branch.
     *
     * ```
     * entries({ git -> git.branches }) { branch ->
     *     action(id = "checkout", title = Message.of(branch.name)) { git -> git.checkout(branch) }
     * }
     * ```
     *
     * The entries of different elements may have the same id. They have neither keys nor a
     * badge, and hold no other list.
     *
     * @param T the type of an element.
     * @param items follows the list.
     * @param limit the most elements that show, the first ones of the list, at most 20.
     * @param describe describes the entries of an element, again when the list changes.
     * @throws IllegalArgumentException if [limit] is not between 1 and 20.
     * @since 1.0.0
     */
    public fun <T> entries(
        items: MenuBarWindow.(state: S) -> Flow<List<T>>,
        limit: Int = MOST,
        describe: MenuBarEntries<S>.(item: T) -> Unit,
    ) {
        require(limit in 1..MOST) { "A menu follows at most $MOST elements" }
        val shared = link
        menu.entries(
            items = { window -> shared.valueIn(window = window, initial = emptyList(), find = items) },
            limit = limit,
        ) { item -> MenuBarEntries(menu = this, link = shared, isListed = true).describe(item) }
    }
}
