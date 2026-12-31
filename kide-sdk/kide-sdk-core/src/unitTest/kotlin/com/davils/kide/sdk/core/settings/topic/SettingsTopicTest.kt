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

package com.davils.kide.sdk.core.settings.topic

import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.sdk.core.Menus
import com.davils.kide.sdk.core.fixture.HomeRoute
import com.davils.kide.sdk.core.fixture.HomeWindow
import com.davils.kide.sdk.core.fixture.ProbePlugin
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kiro.application.addon.navigation.MenuEntries
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.flow.first

private val DATABASES: SettingsTopic = SettingsTopic(id = "com.acme.databases", title = Message.of("Databases"))

private fun outlined(nodes: List<MenuNode>): String = nodes.joinToString(separator = " ") { node ->
    when (node) {
        is MenuNode.Item -> node.label.literal.orEmpty()
        is MenuNode.Group -> "${node.label.literal.orEmpty()}(${outlined(node.children)})"
        is MenuNode.Action, is MenuNode.Command, is MenuNode.Separator -> ""
    }
}

class SettingsTopicTest : FunSpec({
    context("a topic of the settings") {
        test("is a dropdown once two pages belong to it") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(ProbePlugin(DATABASES)).failureOrNull() shouldBe null
                val window = navigation.awaitWindow(HomeWindow)
                val menu = navigation.router.menuOf(window = window, key = Menus.Settings).shouldNotBeNull()
                val alone = menu.nodes.first { nodes -> nodes.isNotEmpty() }
                outlined(alone) shouldBe "Probe"
                val other = createAddon(id = "com.davils.other") {
                    val _ = requires(Navigation)
                    extend(
                        MenuEntries,
                        menu(Menus.Settings) {
                            topics(listOf(SettingsTopic.Plugins, DATABASES)) { item(HomeRoute, label = "Other") }
                        },
                    )
                    start { }
                }
                navigation.host.load(other).failureOrNull() shouldBe null
                val shared = menu.nodes.first { nodes -> outlined(nodes) != "Probe" }
                outlined(shared) shouldBe "Databases(Probe Other)"
            }
        }

        test("is equal to one with the same id, title and icon") {
            val same = SettingsTopic(id = "com.acme.databases", title = Message.of("Databases"))
            same shouldBe DATABASES
            same.hashCode() shouldBe DATABASES.hashCode()
            same shouldNotBe SettingsTopic(id = same.id, title = same.title, icon = IconKey("database"))
            "$same" shouldBe "SettingsTopic(com.acme.databases)"
        }
    }
})
