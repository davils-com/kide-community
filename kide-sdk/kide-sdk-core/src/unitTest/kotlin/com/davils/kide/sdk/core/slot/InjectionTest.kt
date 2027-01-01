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

package com.davils.kide.sdk.core.slot

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilDoesNotExist
import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.fixture.BrokenPlugin
import com.davils.kide.sdk.core.fixture.CollectedInjections
import com.davils.kide.sdk.core.fixture.StillProjectsPage
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kide.sdk.core.page.project.ProjectColumn
import com.davils.kide.sdk.core.page.project.ProjectsPage
import com.davils.kide.sdk.core.page.project.RecentProject
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Instant

private val ID: AddonId = AddonId("com.davils.probe")
private val NORI: RecentProject = RecentProject(name = "Nori", path = "/work/nori", opened = Instant.DISTANT_PAST)
private const val COUNTED: String = "Probe counts 1"

private fun TestNavigation.injections(): List<Injection<*>> {
    val collected = host.addons.find(CollectedInjections).shouldNotBeNull()
    return collected.values.value.map { extension -> extension.value }
}

@Suppress("UNCHECKED_CAST")
private fun TestNavigation.section(): Injection<PageScope<ProjectsPage>> {
    val found = injections().find { injection -> injection.slot === Slots.Projects.Section }
    return found.shouldNotBeNull() as Injection<PageScope<ProjectsPage>>
}

@OptIn(ExperimentalTestApi::class)
class InjectionTest : FunSpec({
    context("what a plugin adds to a page") {
        test("draws with the page it gets, and is gone once the plugin is unloaded") {
            hosted(root = tempdir()) { navigation ->
                val plugin = BrokenPlugin {
                    start {}
                    inject(Slots.Projects.Section) { BasicText("Probe counts ${page.state.value.projects.size}") }
                }
                navigation.load(plugin).failureOrNull() shouldBe null
                val section = navigation.section()
                section.isShown shouldBe true
                section.plugin shouldBe ID.value
                section.name shouldBe "Probe"
                val scope = PageScope(StillProjectsPage(access = section.access, projects = listOf(NORI)))
                runComposeUiTest {
                    setContent { section.Content(scope) }
                    onNodeWithText(COUNTED).assertExists()
                    navigation.unload(ID)?.isClean shouldBe true
                    waitUntilDoesNotExist(hasText(COUNTED))
                }
                section.isShown shouldBe false
                navigation.injections() shouldBe emptyList()
            }
        }

        test("stands at one of the places, each with an id of its own") {
            val slots = listOf(
                Slots.Projects.Toolbar,
                Slots.Projects.Row,
                Slots.Projects.Section,
                Slots.NewProject.Section,
                Slots.Home.Toolbar,
                Slots.Home.Section,
                Slots.Appearance.Section,
                Slots.Themes.Section,
                Slots.Language.Section,
                Slots.Log.Section,
            )
            slots.map { slot -> slot.id }.distinct().size shouldBe slots.size
        }

        test("changes nothing without the capability the manifest has to name") {
            hosted(root = tempdir()) { navigation ->
                val plugin = BrokenPlugin {
                    start {}
                    inject(Slots.Projects.Section) {}
                }
                navigation.load(plugin).failureOrNull() shouldBe null
                val page = StillProjectsPage(access = navigation.section().access, projects = listOf(NORI))
                val row = ProjectRowScope(page = page, project = NORI)
                val refused = shouldThrow<IllegalStateException> { row.page.open(row.project) }
                shouldThrow<IllegalStateException> { page.sort(ProjectColumn.Name) }.message shouldBe refused.message
                refused.message shouldContain "kide.pages"
                "${navigation.section()}" shouldBe "Injection(plugin=com.davils.probe, slot=projects.section)"
                "${navigation.section().access}" shouldBe "PageAccess(com.davils.probe)"
                "${Slots.Home.Toolbar}" shouldBe "Slot(home.toolbar)"
            }
        }
    }

    context("a failure") {
        test("belongs to the plugin when its code is on the way, also behind a cause") {
            hosted(root = tempdir()) { navigation ->
                val plugin = BrokenPlugin {
                    start {}
                    inject(Slots.Projects.Section) {}
                }
                navigation.load(plugin).failureOrNull() shouldBe null
                val section = navigation.section()
                val foreign = IllegalStateException("Unknown")
                foreign.stackTrace = emptyArray()
                section.isInvolvedIn(foreign) shouldBe false
                section.isInvolvedIn(IllegalStateException("Here")) shouldBe true
                val wrapped = IllegalStateException(IllegalArgumentException("Here"))
                wrapped.stackTrace = emptyArray()
                section.isInvolvedIn(wrapped) shouldBe true
            }
        }
    }

    context("a project of the list") {
        test("is the same one at the same place, and keeps its name and its place out of the log") {
            NORI shouldBe RecentProject(name = "Renamed", path = NORI.path, opened = Instant.DISTANT_FUTURE)
            "$NORI" shouldNotContain "ori"
        }
    }
})
