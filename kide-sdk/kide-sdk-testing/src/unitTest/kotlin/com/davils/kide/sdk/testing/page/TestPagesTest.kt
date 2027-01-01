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

package com.davils.kide.sdk.testing.page

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.sdk.core.page.project.ProjectColumn
import com.davils.kide.sdk.core.page.project.ProjectsPageState
import com.davils.kide.sdk.core.page.project.RecentProject
import com.davils.kide.sdk.core.slot.Slot
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kide.sdk.testing.PluginTest
import com.davils.kide.sdk.testing.fixture.ACT
import com.davils.kide.sdk.testing.fixture.DAYS
import com.davils.kide.sdk.testing.fixture.MEBIBYTES
import com.davils.kide.sdk.testing.fixture.Night
import com.davils.kide.sdk.testing.fixture.THEME
import com.davils.kide.sdk.testing.fixture.WidePlugin
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private const val LARGEST: Int = 28
private const val WIDEST: Int = 200
private val NORI: RecentProject = RecentProject(name = "Nori", path = "/work/nori", opened = Instant.DISTANT_PAST)

@OptIn(ExperimentalTestApi::class)
private fun PluginTest<*>.click(slot: Slot<*>, text: String = ACT) {
    runComposeUiTest {
        setContent { Added(slot) }
        onNodeWithText(text).performClick()
    }
}

@OptIn(ExperimentalTestApi::class)
private const val CREATE: String = "create"

class TestPagesTest : FunSpec({
    context("what a plugin adds to a page") {
        test("is drawn, and what it does with the projects is remembered") {
            testPlugin(WidePlugin()) {
                click(Slots.Projects.Toolbar)
                pages.projects.show(ProjectsPageState(listOf(NORI)))
                click(slot = Slots.Projects.Row, text = NORI.name)
                pages.projects.calls shouldBe listOf(
                    PageCall("search", "nori"),
                    PageCall("sort", ProjectColumn.Name, false),
                    PageCall(CREATE),
                    PageCall("open", NORI),
                    PageCall("forget", NORI),
                )
                val first = pages.projects.calls.first()
                first.toString() shouldBe "search(nori)"
            }
        }

        test("reaches a new project and an open one") {
            testPlugin(WidePlugin()) {
                click(Slots.NewProject.Section)
                click(Slots.Home.Section)
                val names = pages.newProject.calls.map { call -> call.action }
                names shouldBe listOf("rename", "relocate", "choose", CREATE, "cancel")
                pages.home.calls shouldBe listOf(PageCall("close"))
            }
        }

        test("reaches the settings") {
            testPlugin(WidePlugin()) {
                val slots = listOf(
                    Slots.Appearance.Section,
                    Slots.Themes.Section,
                    Slots.Language.Section,
                    Slots.Log.Section,
                )
                slots.forEach { slot -> click(slot) }
                pages.appearance.calls shouldBe listOf(
                    PageCall("recolor", ColorMode.Dark),
                    PageCall("resize", LARGEST),
                    PageCall("rescale", WIDEST),
                )
                pages.themes.calls shouldBe listOf(
                    PageCall("choose", THEME),
                    PageCall(CREATE, Night),
                    PageCall("change", THEME, Night),
                    PageCall("remove", THEME),
                )
                pages.language.calls shouldBe listOf(PageCall("speak", "en"))
                pages.log.calls shouldBe listOf(
                    PageCall("record", LogLevel.Debug),
                    PageCall("keepFor", DAYS),
                    PageCall("keepAtMost", MEBIBYTES),
                )
            }
        }

        test("is nothing where the plugin adds nothing, and once it is unloaded") {
            testPlugin(WidePlugin()) {
                unload() shouldBe true
                runComposeUiTest {
                    setContent {
                        Added(Slots.Home.Toolbar)
                        Added(Slots.Home.Section)
                    }
                    onNodeWithText(ACT).assertDoesNotExist()
                }
            }
        }
    }
})
