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

package com.davils.kide.engine.core.fixture.menubar

import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.message.Message
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 10.seconds

private fun textOf(message: Message): String = message.text(Formats(Language.Root))

internal val MenuNode.text: String
    get() = when (this) {
        is MenuNode.Item -> textOf(label)
        is MenuNode.Group -> textOf(label)
        is MenuNode.Action -> textOf(label)
        is MenuNode.Command -> textOf(label)
        is MenuNode.Separator -> "-"
    }

internal fun List<MenuNode>.menu(title: String): List<MenuNode> {
    val menus = filterIsInstance<MenuNode.Group>()
    return menus.find { menu -> menu.text == title }?.children.orEmpty()
}

internal fun List<MenuNode>.texts(vararg path: String): List<String> {
    val shown = path.fold(this) { nodes, title -> nodes.menu(title) }
    return shown.map { node -> node.text }
}

internal fun List<MenuNode>.action(title: String): MenuNode.Action? {
    val actions = filterIsInstance<MenuNode.Action>()
    return actions.find { action -> action.text == title }
}

internal suspend fun MenuTree.await(isReached: (nodes: List<MenuNode>) -> Boolean): List<MenuNode> =
    withTimeout(PATIENCE) { nodes.first(isReached) }

internal suspend fun MenuTree.awaitAction(
    vararg path: String,
    isReached: (action: MenuNode.Action) -> Boolean = { action -> action.isEnabled },
): MenuNode.Action {
    val find = { nodes: List<MenuNode> ->
        val level = path.dropLast(1).fold(nodes) { found, title -> found.menu(title) }
        level.action(path.last())?.takeIf(isReached)
    }
    val shown = await { nodes -> find(nodes) != null }
    return find(shown).shouldNotBeNull()
}
