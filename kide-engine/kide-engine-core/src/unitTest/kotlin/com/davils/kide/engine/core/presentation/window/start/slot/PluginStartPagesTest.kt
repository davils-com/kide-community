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

package com.davils.kide.engine.core.presentation.window.start.slot

import com.davils.kide.engine.core.data.dto.project.TemplateRecord
import com.davils.kide.engine.core.fixture.plugin.granted
import com.davils.kide.engine.core.fixture.project.ProjectCreation
import com.davils.kide.engine.core.fixture.project.ProjectsStart
import com.davils.kide.engine.core.fixture.project.recentProject
import com.davils.kide.engine.core.fixture.started
import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.sdk.core.page.project.ProjectColumn
import com.davils.kide.sdk.core.page.project.RecentProject
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.translation.core.message.Message
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlin.time.Instant
import com.davils.kide.engine.core.domain.model.project.RecentProject as KnownProject

private val TEMPLATE: TemplateRecord =
    TemplateRecord(id = "a.b", title = Message.of("B"), description = null, icon = IconKey("folder"))
private const val GONE: String = "/home/ada/Gone"

private fun projectAt(path: String): RecentProject =
    RecentProject(name = "Any", path = path, opened = Instant.DISTANT_PAST)

class PluginStartPagesTest : FunSpec({
    context("the page with the projects") {
        test("does for a plugin what it does for the user, and nothing once it is gone") {
            granted(tempdir()) { access ->
                val listed = listOf(recentProject("Nori"), recentProject("Kasse"), recentProject("Gone"))
                val start = ProjectsStart(projects = listed, missing = setOf(GONE))
                val controller = start.controller
                started(controller) {
                    val _ = controller.state.first { state ->
                        val found = state.recent.projects
                        found.any(KnownProject::isMissing)
                    }
                    val link = PageLink(sharedOf(controller.state.value))
                    val page = PluginProjectsPage(link = link, access = access, controller = controller)
                    page.sort(column = ProjectColumn.Name, isDescending = true)
                    page.search("a")
                    val shared = sharedOf(controller.state.value)
                    shared.projects.map { project -> project.name } shouldBe listOf("Nori", "Kasse", "Gone")
                    shared.query shouldBe "a"
                    shared.column shouldBe ProjectColumn.Name
                    listOf(GONE, "/etc").forEach { path -> page.open(projectAt(path)) }
                    controller.state.value.isBusy shouldBe false
                    page.forget(projectAt("/home/ada/Kasse"))
                    val _ = controller.state.first { state -> state.recent.projects.size == 2 }
                    page.create()
                    page.open(projectAt("/home/ada/Nori"))
                    val records = start.source.records
                    val _ = records.changes.first { open -> open.size == 1 }
                    start.opened() shouldBe listOf("/home/ada/Nori")
                    start.created.get() shouldBe 1
                    link.end()
                    page.search("b")
                    controller.state.value.query shouldBe "a"
                }
            }
        }
    }

    context("the page that creates a project") {
        test("takes the values of a plugin and knows only the kinds it offers") {
            granted(tempdir()) { access ->
                val creation = ProjectCreation(listOf(TEMPLATE))
                val controller = creation.controller
                started(controller) {
                    val link = PageLink(sharedOf(controller.state.value))
                    val page = PluginNewProjectPage(link = link, access = access, controller = controller)
                    page.rename("Nori")
                    page.relocate("/work")
                    page.choose(TEMPLATE.id)
                    page.choose("absent")
                    val state = controller.state.first { state -> sharedOf(state).isValid }
                    sharedOf(state).kind shouldBe TEMPLATE.id
                    sharedOf(state).kinds.map { kind -> kind.id } shouldBe listOf(TEMPLATE.id)
                    page.create()
                    val _ = creation.source.created.first { created -> created.size == 1 }
                    creation.created().map { project -> project.name } shouldBe listOf("Nori")
                    val _ = controller.state.first { found -> !found.isBusy }
                    page.cancel()
                }
            }
        }
    }
})
