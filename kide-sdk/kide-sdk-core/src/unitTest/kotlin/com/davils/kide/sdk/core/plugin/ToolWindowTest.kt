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

package com.davils.kide.sdk.core.plugin

import androidx.compose.foundation.text.BasicText
import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.fixture.BrokenPlugin
import com.davils.kide.sdk.core.fixture.CollectedHandles
import com.davils.kide.sdk.core.fixture.HomeWindow
import com.davils.kide.sdk.core.fixture.ToolRoute
import com.davils.kide.sdk.core.fixture.arrive
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.workspace.Tool
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private val ID: AddonId = AddonId("com.davils.probe")

private val EVERY_EDGE: Set<DockEdge> = setOf(DockEdge.End, DockEdge.Bottom)

private val ALLOWED: Map<ToolWindowPlace, Pair<DockEdge, Set<DockEdge>>> = mapOf(
    ToolWindowPlace.Right to (DockEdge.End to EVERY_EDGE),
    ToolWindowPlace.Bottom to (DockEdge.Bottom to EVERY_EDGE),
    ToolWindowPlace.RightOnly to (DockEdge.End to setOf(DockEdge.End)),
    ToolWindowPlace.BottomOnly to (DockEdge.Bottom to setOf(DockEdge.Bottom)),
)

private fun toolPlugin(
    place: ToolWindowPlace = ToolWindowPlace.Bottom,
    badge: (Unit) -> Flow<Badge?> = { flowOf(null) },
): Plugin<Unit> = BrokenPlugin {
    start {
        val levels = listOf(NoticeLevel.Info, NoticeLevel.Error)
        levels.forEach { level -> notices.show(Notice(title = Message.of("Counted"), level = level)) }
    }
    val _ = toolWindow(
        route = ToolRoute,
        id = "tool",
        title = Message.of("Tool"),
        icon = IconKey("bug"),
        place = place,
        badge = badge,
    ) { BasicText("Tool") }
}

private suspend fun TestNavigation.tool(): Tool<*> {
    val window = awaitWindow(HomeWindow)
    val pages = window.pages
    pages.arrive(ToolRoute)
    val stack = pages.stack.value
    val entry = stack.top.shouldNotBeNull()
    return entry.destination.tool.shouldNotBeNull()
}

private fun TestNavigation.handle(): PluginHandle? {
    val handles = host.addons.find(CollectedHandles).shouldNotBeNull()
    val loaded = handles.values.value.map { extension -> extension.value }
    return loaded.singleOrNull()
}

class ToolWindowTest : FunSpec({
    context("a tool window of a plugin") {
        test("comes to the edge the plugin names, with the badge it follows") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(toolPlugin { flowOf(Badge.Dot) }).failureOrNull() shouldBe null
                val tool = navigation.tool()
                tool.edge shouldBe DockEdge.Bottom
                tool.icon shouldBe IconKey("bug")
                val badge = tool.badge.shouldNotBeNull()
                withTimeout(5.seconds) { badge.first { found -> found != null } } shouldBe Badge.Dot
            }
        }

        test("may be moved only to the edges its place allows") {
            ToolWindowPlace.entries.forEach { place ->
                hosted(root = tempdir()) { navigation ->
                    navigation.load(toolPlugin(place)).failureOrNull() shouldBe null
                    val tool = navigation.tool()
                    tool.edge to tool.edges shouldBe ALLOWED.getValue(place)
                }
            }
        }

        test("goes without its badge when that fails, and the plugin runs on") {
            hosted(root = tempdir()) { navigation ->
                val badges = flow {
                    emit(Badge.Dot)
                    error("The secret of the user")
                }
                navigation.load(toolPlugin { badges }).failureOrNull() shouldBe null
                val tool = navigation.tool()
                val badge = tool.badge.shouldNotBeNull()
                withTimeout(5.seconds) { badge.first { found -> found == null } } shouldBe null
                navigation.handle()?.id shouldBe ID.value
            }
        }
    }

    context("what the engine holds of a plugin") {
        test("tells what the plugin says until it is unloaded, and what it takes part in") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(toolPlugin()).failureOrNull() shouldBe null
                val handle = navigation.handle().shouldNotBeNull()
                handle.name shouldBe "Probe"
                handle.isInvolvedIn(IllegalStateException("Thrown here")) shouldBe true
                navigation.unload(ID)?.isClean shouldBe true
                handle.notices.toList().map { notice -> notice.level } shouldBe NoticeLevel.entries.filter { level ->
                    level != NoticeLevel.Warning
                }
                navigation.handle().shouldBeNull()
            }
        }
    }
})
