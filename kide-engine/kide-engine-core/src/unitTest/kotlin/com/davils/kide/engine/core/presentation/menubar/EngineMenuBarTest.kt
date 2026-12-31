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

package com.davils.kide.engine.core.presentation.menubar

import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.fixture.menubar.MenuBarMock
import com.davils.kide.engine.core.fixture.menubar.await
import com.davils.kide.engine.core.fixture.menubar.awaitAction
import com.davils.kide.engine.core.fixture.menubar.texts
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.application.testing.testNavigation
import com.davils.kiro.ui.components.docking.layout.DockEdge
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Clock

private const val FILE: String = "File"
private const val VIEW: String = "View"
private const val WINDOW: String = "Window"
private const val RECENT: String = "Recently opened"
private const val TOOLS: String = "Tool windows"
private const val PROJECTS: String = "Open projects"
private const val DESK: String = "desk"
private const val NORI: String = "Nori"
private const val KASSE: String = "Kasse"
private const val SEARCH: String = "Search"
private const val FIND: String = "search"
private const val LINE: String = "-"

private val Desk = destination<DeskRoute, NoController>(id = DESK, path = DESK) {
    decode { DeskRoute }
    title { _ -> "Desk" }
    content { _ -> }
}

private val SearchTool = destination<SearchRoute, NoController>(id = FIND, path = FIND) {
    decode { SearchRoute }
    title { _ -> SEARCH }
    tool {
        icon = IconKey(FIND)
        edge = DockEdge.End
    }
    content { _ -> }
}

private val DeskWindow: WindowKind<NoController> = windowKind(id = DESK) {
    start(Desk)
    workspace { edges = setOf(DockEdge.End) }
}

private fun recentOf(name: String, place: String): RecentProject =
    RecentProject(path = "$place/$name", place = place, name = name, opened = Clock.System.now())

private fun projectOf(name: String): Project =
    Project(key = name.lowercase(), name = name, path = "/work/$name", root = Path.parse("project-1://"))

private suspend fun described(
    source: MenuBarMock = MenuBarMock(),
    isNative: Boolean = false,
    test: suspend (bar: MenuTree) -> Unit,
) {
    scoped { scope ->
        val navigation = testNavigation(scope) {
            windows(DeskWindow)
            destinations(Desk, SearchTool)
            menus(EngineMenuBar(source = source, isNative = isNative).describe())
        }
        val window = navigation.awaitWindow(DeskWindow)
        source.window = window
        test(navigation.router.menuOf(window = window, key = Menus.Bar).shouldNotBeNull())
        val _ = navigation.stop()
    }
}

class EngineMenuBarTest : FunSpec({
    context("the menu bar of Kide") {
        test("has a menu for every part of the work, each with its commands") {
            described { bar ->
                val nodes = bar.await { found -> found.isNotEmpty() }
                nodes.texts() shouldContainExactly listOf(FILE, "Edit", VIEW, "Navigate", WINDOW, "Help")
                nodes.texts(FILE) shouldContainExactly listOf(
                    "New project…",
                    "Open project…",
                    RECENT,
                    "Show projects",
                    "Close project",
                    LINE,
                    "Settings…",
                    "Plugins…",
                    LINE,
                    "Quit Kide",
                )
                nodes.texts("Edit").count { text -> text == LINE } shouldBe 2
                nodes.texts("Help") shouldContainExactly listOf("Log…", LINE, "About Kide")
            }
        }

        test("leaves settings, quitting and what is about Kide to the menu of the application on macOS") {
            described(isNative = true) { bar ->
                val nodes = bar.await { found -> found.isNotEmpty() }
                nodes.texts(FILE).takeLast(2) shouldContainExactly listOf(LINE, "Plugins…")
                nodes.texts("Help") shouldContainExactly listOf("Log…")
            }
        }

        test("shows the projects that were open before, and tells two of the same name apart") {
            val source = MenuBarMock()
            described(source) { bar ->
                val empty = bar.await { found -> found.texts(FILE, RECENT).isNotEmpty() }
                empty.texts(FILE, RECENT) shouldContainExactly listOf("Nothing opened before")
                source.known.value = listOf(
                    recentOf(name = NORI, place = "/a"),
                    recentOf(name = NORI, place = "/b"),
                    recentOf(name = KASSE, place = "/a"),
                )
                val shown = bar.await { found -> KASSE in found.texts(FILE, RECENT) }
                shown.texts(FILE, RECENT) shouldContainExactly listOf("Nori (/a)", "Nori (/b)", KASSE)
                bar.run(bar.awaitAction(FILE, RECENT, "Nori (/b)")) shouldBe true
                source.calls.value shouldContainExactly listOf("open /b/Nori")
                source.readiness.value = false
                val _ = bar.awaitAction(FILE, RECENT, KASSE) { action -> !action.isEnabled }
            }
        }

        test("marks the tool windows that are open, and opens and closes them") {
            val source = MenuBarMock()
            described(source) { bar ->
                val closed = bar.awaitAction(VIEW, TOOLS, SEARCH)
                closed.isOn shouldBe false
                bar.run(closed) shouldBe true
                val opened = bar.awaitAction(VIEW, TOOLS, SEARCH) { action -> action.isOn }
                bar.run(opened) shouldBe true
                val _ = bar.awaitAction(VIEW, TOOLS, SEARCH) { action -> !action.isOn }
            }
        }

        test("leads to an open project and marks that of the window") {
            val source = MenuBarMock()
            described(source) { bar ->
                val empty = bar.awaitAction(WINDOW, PROJECTS, "No project is open") { action ->
                    !action.isEnabled
                }
                bar.run(empty) shouldBe false
                source.open.value = listOf(projectOf(NORI), projectOf(KASSE))
                source.shown.value = "nori"
                val _ = bar.awaitAction(WINDOW, PROJECTS, NORI) { action -> action.isOn }
                bar.run(bar.awaitAction(WINDOW, PROJECTS, KASSE) { action -> !action.isOn }) shouldBe true
                source.calls.value shouldContainExactly listOf("focus kasse")
            }
        }
    }
})
