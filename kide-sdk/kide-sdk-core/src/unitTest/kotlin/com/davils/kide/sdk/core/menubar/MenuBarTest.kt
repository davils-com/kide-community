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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.fixture.CollectedHandles
import com.davils.kide.sdk.core.fixture.Desk
import com.davils.kide.sdk.core.fixture.DeskPlugin
import com.davils.kide.sdk.core.fixture.HomeWindow
import com.davils.kide.sdk.core.fixture.SharedProjects
import com.davils.kide.sdk.core.fixture.SharedProjectsAddon
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kide.sdk.core.plugin.PluginHandle
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 5.seconds

private const val COLOR: String = "Color"

private const val PAPERS: String = "Papers"

private fun textOf(message: Message): String = message.text(Formats(Language.Root))

private fun textOf(node: MenuNode): String = when (node) {
    is MenuNode.Item -> textOf(node.label)
    is MenuNode.Group -> textOf(node.label)
    is MenuNode.Action -> textOf(node.label)
    is MenuNode.Command -> textOf(node.label)
    is MenuNode.Separator -> "-"
}

private fun childrenOf(nodes: List<MenuNode>, title: String): List<MenuNode> {
    val menus = nodes.filterIsInstance<MenuNode.Group>()
    return menus.find { menu -> textOf(menu) == title }?.children.orEmpty()
}

private fun allOf(nodes: List<MenuNode>): List<MenuNode> =
    nodes.flatMap { node -> listOf(node) + allOf((node as? MenuNode.Group)?.children.orEmpty()) }

private fun actionIn(nodes: List<MenuNode>, title: String): MenuNode.Action? {
    val actions = allOf(nodes).filterIsInstance<MenuNode.Action>()
    return actions.find { action -> textOf(action) == title }
}

private suspend fun MenuTree.await(isReached: (List<MenuNode>) -> Boolean): List<MenuNode> =
    withTimeout(PATIENCE) { nodes.first(isReached) }

private suspend fun MenuTree.awaitEnabled(title: String, isEnabled: Boolean = true): MenuNode.Action {
    val shown = await { found -> actionIn(found, title)?.isEnabled == isEnabled }
    return actionIn(shown, title).shouldNotBeNull()
}

private suspend fun TestNavigation.bar(): MenuTree =
    router.menuOf(window = awaitWindow(HomeWindow), key = Menus.Bar).shouldNotBeNull()

private fun TestNavigation.projects(): SharedProjects = host.addons.find(SharedProjectsAddon).shouldNotBeNull()

private fun TestNavigation.handle(): PluginHandle {
    val handles = host.addons.find(CollectedHandles).shouldNotBeNull()
    val [handle] = handles.values.value
    return handle.value
}

class MenuBarTest : FunSpec({
    context("the part of a plugin in the menu bar") {
        test("lies in a menu of Kide and in one of its own") {
            hosted(root = tempdir()) { navigation ->
                val desk = Desk()
                navigation.load(DeskPlugin(desk)).failureOrNull() shouldBe null
                val bar = navigation.bar()
                desk.papers.value = listOf("bill", "letter", "map")
                val nodes = bar.await { found -> childrenOf(childrenOf(found, "Desk"), PAPERS).isNotEmpty() }
                nodes.map(::textOf) shouldContainExactly listOf("view", "-", "Desk")
                val tools = childrenOf(nodes, "view")
                tools.map(::textOf) shouldContainExactly listOf("Desk", "Whole desk", "Drawer")
                val own = childrenOf(nodes, "Desk")
                val first = own.map(::textOf).takeWhile { text -> text != COLOR }
                first shouldContainExactly listOf("Sort", "Bold", "-", "Shred")
                childrenOf(own, PAPERS).map(::textOf) shouldContainExactly listOf("bill", "letter")
                childrenOf(own, COLOR).map(::textOf) shouldContainExactly listOf("red", "blue")
                val _ = bar.await { found ->
                    val items = allOf(found).filterIsInstance<MenuNode.Item>()
                    items.any { item -> item.badge == Badge.Count(desk.papers.value.size) }
                }
            }
        }

        test("is grey without a project, unless an entry needs none") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(DeskPlugin(Desk())).failureOrNull() shouldBe null
                val bar = navigation.bar()
                val _ = bar.awaitEnabled("blue")
                val nodes = bar.nodes.value
                actionIn(nodes, "Bold")?.isEnabled shouldBe false
                val items = allOf(nodes).filterIsInstance<MenuNode.Item>()
                items.map { item -> item.isEnabled } shouldContainExactly listOf(false, false, false)
                val _ = navigation.projects().show("Nori")
                val _ = bar.awaitEnabled("Bold")
                val _ = bar.await { found ->
                    val pages = allOf(found).filterIsInstance<MenuNode.Item>()
                    pages.all { item -> item.isEnabled }
                }
            }
        }

        test("follows the state of the plugin and gives an action its project") {
            hosted(root = tempdir()) { navigation ->
                val desk = Desk()
                navigation.load(DeskPlugin(desk)).failureOrNull() shouldBe null
                val _ = navigation.projects().show("Nori")
                val bar = navigation.bar()
                val _ = bar.awaitEnabled("Sort", isEnabled = false)
                desk.opened.value = true
                bar.run(bar.awaitEnabled("Sort")) shouldBe true
                bar.run(bar.awaitEnabled("Bold")) shouldBe true
                desk.bold.value shouldBe true
                val _ = bar.await { found -> actionIn(found, "Bold")?.isOn == true }
                bar.run(bar.awaitEnabled("blue")) shouldBe true
                val _ = bar.await { found -> actionIn(found, "blue")?.isOn == true }
                val _ = bar.await { found -> actionIn(found, "red")?.isOn == false }
                bar.run(bar.awaitEnabled("Open")) shouldBe true
                desk.read.value shouldContainExactly listOf("sort in Nori", "true in MenuBarWindow(hasProject=true)")
            }
        }

        test("opens no page in a window without a project") {
            hosted(root = tempdir()) { navigation ->
                val desk = Desk()
                navigation.load(DeskPlugin(desk)).failureOrNull() shouldBe null
                val bar = navigation.bar()
                bar.run(bar.awaitEnabled("Open")) shouldBe true
                desk.read.value shouldContainExactly listOf("false in MenuBarWindow(hasProject=false)")
            }
        }

        test("loses only the entry that fails, and tells which one") {
            hosted(root = tempdir()) { navigation ->
                val desk = Desk()
                navigation.load(DeskPlugin(desk)).failureOrNull() shouldBe null
                val _ = navigation.projects().show("Nori")
                val bar = navigation.bar()
                bar.run(bar.awaitEnabled("Fail")) shouldBe false
                val failure = withTimeout(PATIENCE) { navigation.handle().failures.first() }
                textOf(failure) shouldBe "Fail"
                val _ = bar.awaitEnabled("Weak")
                val _ = desk.breaking.complete(Unit)
                val _ = bar.awaitEnabled("Weak", isEnabled = false)
                actionIn(bar.nodes.value, "Bold")?.isEnabled shouldBe true
            }
        }

        test("goes with the plugin") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(DeskPlugin(Desk())).failureOrNull() shouldBe null
                val bar = navigation.bar()
                val _ = bar.await { found -> found.isNotEmpty() }
                val failures = navigation.handle().failures
                navigation.unload(AddonId("com.davils.probe"))?.isClean shouldBe true
                bar.await { found -> found.isEmpty() } shouldBe emptyList()
                withTimeout(PATIENCE) { failures.toList() } shouldBe emptyList()
                navigation.load(DeskPlugin(Desk())).failureOrNull() shouldBe null
            }
        }
    }
})
