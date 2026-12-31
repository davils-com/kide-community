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

package com.davils.kide.sdk.testing.menubar

import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.testing.internal.PluginHost
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.ui.core.Theme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 3.seconds

private const val LINE: String = "-"

private fun textOf(node: MenuNode): String {
    val message = when (node) {
        is MenuNode.Item -> node.label
        is MenuNode.Group -> node.label
        is MenuNode.Action -> node.label
        is MenuNode.Command -> node.label
        is MenuNode.Separator -> return LINE
    }
    val theme = Theme.light()
    return message.text(theme.formats)
}

private fun labelsOf(nodes: List<MenuNode>): List<String> = nodes.flatMap { node ->
    val text = textOf(node)
    val group = node as? MenuNode.Group
    group?.run { labelsOf(children).map { label -> "$text/$label" } } ?: listOf(text)
}

private fun nodeAt(nodes: List<MenuNode>, path: List<String>): MenuNode? {
    val menus = path.dropLast(1).fold(nodes) { level, title ->
        val menu = level.find { node -> node is MenuNode.Group && textOf(node) == title }
        (menu as? MenuNode.Group)?.children.orEmpty()
    }
    return menus.find { node -> node !is MenuNode.Separator && textOf(node) == path.last() }
}

private fun entryOf(node: MenuNode): TestMenuEntry = TestMenuEntry(
    title = textOf(node),
    isEnabled = node.isChosen(),
    isOn = markOf(node),
    badge = badgeOf(node),
)

private fun MenuNode.isChosen(): Boolean = when (this) {
    is MenuNode.Item -> isEnabled
    is MenuNode.Action -> isEnabled
    is MenuNode.Group -> true
    is MenuNode.Command, is MenuNode.Separator -> false
}

private fun markOf(node: MenuNode): Boolean? {
    val marked = (node as? MenuNode.Action)?.takeIf { action -> action.mark != null }
    return marked?.isOn
}

private fun badgeOf(node: MenuNode): Badge? = (node as? MenuNode.Item)?.badge

/**
 * The menu bar of Kide in a test: it reads what the plugin adds with `menuBar` and chooses an entry as the user does.
 *
 * ```
 * testPlugin(GitPlugin()) {
 *     openProject("Nori")
 *     menuBar.await("Git", "Commit") { entry -> entry.isEnabled }
 *     menuBar.choose("Git", "Commit") shouldBe true
 * }
 * ```
 *
 * It is the bar of the main window, whose project is the one the user worked in last. The menus of Kide are there under
 * their English titles, such as `View`, but hold only what the plugin adds. An entry for a shortcut always counts as
 * grey, since only a drawn window handles its keys.
 *
 * @since 1.0.0
 */
public class TestMenuBar internal constructor(private val host: PluginHost) {
    /**
     * Reads the titles of the entries in their order: that of an entry in a menu follows the title of the menu and a
     * `/`, and a line between two entries is `-`.
     *
     * @return the titles.
     * @since 1.0.0
     */
    public suspend fun labels(): List<String> {
        val nodes = tree().nodes.value
        return labelsOf(nodes.filter { node -> node is MenuNode.Group })
    }

    /**
     * Waits for an entry to be there as the test expects it, since the bar follows the state of the plugin a moment
     * later.
     *
     * @param path the title of the entry, after those of the menus it lies in.
     * @param isExpected tells whether the entry stands as expected.
     * @return the entry.
     * @throws IllegalStateException if it is not there after a few seconds. The message names the entries that are.
     * @since 1.0.0
     */
    public suspend fun await(
        vararg path: String,
        isExpected: (entry: TestMenuEntry) -> Boolean = { _ -> true },
    ): TestMenuEntry {
        val node = awaited(path = path.toList(), isExpected = isExpected)
        return node?.let(::entryOf) ?: error("The menu bar has no such entry ${path.toList()}, only ${labels()}")
    }

    /**
     * Chooses an entry, once it is there and can be chosen. An action that suspends has ended when this returns.
     *
     * @param path the title of the entry, after those of the menus it lies in.
     * @return whether the entry did what it is for: `false` for one that is not there or still grey after a few seconds
     *   and for one that failed.
     * @since 1.0.0
     */
    public suspend fun choose(vararg path: String): Boolean {
        val node = awaited(path = path.toList()) { entry -> entry.isEnabled }
        val tree = tree()
        val isRun = (node as? MenuNode.Action)?.let { action -> tree.run(action) }
        val shown = (node as? MenuNode.Item)?.let { item -> tree.select(item) }
        return isRun ?: (shown?.isSuccess == true)
    }

    override fun toString(): String = "TestMenuBar"

    private suspend fun awaited(path: List<String>, isExpected: (entry: TestMenuEntry) -> Boolean): MenuNode? {
        require(path.isNotEmpty()) { "An entry of the menu bar has a title" }
        val find = { nodes: List<MenuNode> ->
            nodeAt(nodes = nodes, path = path)?.takeIf { node -> isExpected(entryOf(node)) }
        }
        val nodes = tree().nodes
        val found = withTimeoutOrNull(PATIENCE) { nodes.first { level -> find(level) != null } }
        return found?.let(find)
    }

    private suspend fun tree(): MenuTree {
        val router = host.navigation.router
        return checkNotNull(router.menuOf(window = host.window(), key = Menus.Bar)) { "The window has no menu bar" }
    }
}
