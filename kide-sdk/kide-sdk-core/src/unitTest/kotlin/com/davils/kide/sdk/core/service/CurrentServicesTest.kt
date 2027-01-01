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

package com.davils.kide.sdk.core.service

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.sdk.core.fixture.DrawnPage
import com.davils.kide.sdk.core.fixture.HomeWindow
import com.davils.kide.sdk.core.fixture.ProbeRoute
import com.davils.kide.sdk.core.fixture.SharedProjects
import com.davils.kide.sdk.core.fixture.SharedProjectsAddon
import com.davils.kide.sdk.core.fixture.arrive
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.service.Book
import com.davils.kide.sdk.core.fixture.service.shelf
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.ProjectContent
import com.davils.kide.sdk.core.project.currentProject
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.translation.core.message.Message
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val SHARED: String = "shared"

private fun TestNavigation.projects(): SharedProjects {
    val found = host.addons.find(SharedProjectsAddon)
    return found.shouldNotBeNull()
}

private suspend fun TestNavigation.drawn(): @Composable () -> Unit {
    val pages = awaitWindow(HomeWindow).pages
    pages.arrive(ProbeRoute)
    val entry = pages.stack.value.top
    val shown = entry.shouldNotBeNull()
    return { DrawnPage(shown.destination) }
}

@OptIn(ExperimentalTestApi::class)
class CurrentServicesTest : FunSpec({
    context("a page of a plugin") {
        test("finds the services of its project, and those of the plugin without one") {
            hosted(root = tempdir()) { navigation ->
                val _ = navigation.shelf("kide.projects") {
                    services {
                        single { Book(SHARED) }
                        perProject(name = "own") { Book("of ${service<Project>().name}") }
                    }
                    val _ = page(ProbeRoute, id = "home", title = Message.of("Shelf")) { _ ->
                        val name = currentProject()?.let { "own" }
                        BasicText("${currentService<Book>(name)}")
                    }
                }
                val content = navigation.drawn()
                val projects = navigation.projects()
                val nori = projects.show("Nori")
                runComposeUiTest {
                    setContent { content() }
                    onNodeWithText(SHARED).assertExists()
                }
                runComposeUiTest {
                    setContent { ProjectContent(nori) { content() } }
                    onNodeWithText("of Nori").assertExists()
                }
            }
        }

        test("finds the services of the plugin where none belongs to a project") {
            hosted(root = tempdir()) { navigation ->
                val _ = navigation.shelf {
                    services { single { Book(SHARED) } }
                    val _ = page(ProbeRoute, id = "home", title = Message.of("Shelf")) { _ ->
                        BasicText("${currentService<Book>()}")
                    }
                }
                val content = navigation.drawn()
                val projects = navigation.projects()
                val nori = projects.show("Nori")
                runComposeUiTest {
                    setContent { ProjectContent(nori) { content() } }
                    onNodeWithText(SHARED).assertExists()
                }
            }
        }
    }

    context("anything else") {
        test("has no services") {
            val refused = shouldThrow<IllegalStateException> {
                runComposeUiTest { setContent { val _ = currentServices() } }
            }
            refused.message shouldBe "Only what a plugin adds to Kide has services"
        }
    }
})
