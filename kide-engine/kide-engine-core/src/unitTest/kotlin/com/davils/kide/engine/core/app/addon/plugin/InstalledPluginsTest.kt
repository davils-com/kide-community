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

package com.davils.kide.engine.core.app.addon.plugin

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.loader.LoaderEvent
import com.davils.kide.engine.core.app.EngineShell
import com.davils.kide.engine.core.data.source.project.ProjectSource
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.awaitCount
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.links
import com.davils.kide.engine.core.fixture.project.settingsEntrance
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.project.stateOf
import com.davils.kide.engine.core.fixture.project.tree
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.fixture.told
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.core.Application
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import java.io.File
import java.lang.management.ManagementFactory
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val POLL: Duration = 100.milliseconds
private val PROJECTS: AddonId = AddonId(Projects.ADDON)
private const val SETTINGS_FILE: String = "com-davils-note.yaml"
private const val PATIENCE: Long = 10_000L
private const val NOTE_LINK: String = "/plugins/com.davils.note/note"
private const val PINS_LINK: String = "/plugins/com.davils.note/pins"

private val Application.router: Router
    get() {
        val addons = host.addons
        return addons.find(Navigation).shouldNotBeNull()
    }

private suspend fun Application.installed(archives: PluginArchives) {
    plugins.install(archive = archives.signed(), isTrusting = true) shouldBe null
}

@OptIn(ExperimentalTestApi::class)
private suspend fun Application.showNote(window: WindowHandle) {
    listOf(NOTE_LINK, PINS_LINK).forEach { link ->
        val opened = router.links.open(text = link, target = LinkTarget.Window(window.id))
        opened.isSuccess shouldBe true
    }
    showWindow(window) {
        awaitText("first")
        awaitText("first pin")
    }
}

private suspend fun Application.settingsWindow(): WindowHandle {
    val _ = finishOnboarding()
    settingsEntrance.open()
    val [_, window] = awaitWindows(START_WINDOW, SETTINGS_WINDOW)
    return window
}

@OptIn(ExperimentalTestApi::class)
class InstalledPluginsTest : FunSpec({
    context("a plugin that runs") {
        test("adds its page and its settings, and takes them along when it is switched off") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val links = application.router.links
                val places = listOf(NOTE_LINK, "/settings/plugins/com.davils.note")
                application.installed(archives)
                val _ = application.createProject("Nori", tempdir(), application.finishOnboarding())
                places.filterNot { place -> links.open(place).isSuccess } shouldBe emptyList()
                application.plugins.enable(id = PluginArchives.NOTE, isEnabled = false) shouldBe null
                val left = links.open(places.first())
                left.isSuccess shouldBe false
            }
        }

        test("leaves its classes to the garbage collector once it is uninstalled") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.installed(archives)
                val work = tempdir()
                val start = application.finishOnboarding()
                val project = application.createProject(name = "Nori", location = work, start = start, kind = "Notes")
                application.showNote(project)
                work.resolve("Nori").tree().keys shouldBe setOf(".kide/project.yaml", "notes/Nori.md")
                coroutineScope {
                    val topic = application.host.events[LoaderEvent.TOPIC]
                    val events = topic.events()
                    val released = events.filter { envelope ->
                        envelope.payload is LoaderEvent.Collected || envelope.payload is LoaderEvent.Retained
                    }
                    val gone = async(start = CoroutineStart.UNDISPATCHED) { released.first() }
                    application.plugins.uninstall(id = PluginArchives.NOTE, isErasing = true) shouldBe null
                    val memory = ManagementFactory.getMemoryMXBean()
                    while (!gone.isCompleted) {
                        Snapshot.sendApplyNotifications()
                        memory.gc()
                        delay(POLL)
                    }
                    project.stateOf(NOTE_LINK) shouldBe WorkspaceViewState.Missing
                    project.links() shouldBe listOf(NOTE_LINK)
                    val told = application.told.map { notice -> notice.plugin to notice.route }
                    told shouldBe listOf(PluginArchives.NOTE to null)
                    val last = gone.await()
                    val _ = last.payload.shouldBeInstanceOf<LoaderEvent.Collected>()
                    val addons = application.host.addons
                    val projects = addons.find(PROJECTS, ProjectSource::class).shouldNotBeNull()
                    projects.templates.current() shouldBe emptyList()
                    projects.records.current().map { project -> project.name } shouldBe listOf("Nori")
                }
            }
        }
    }

    context("the settings of a plugin") {
        test("are changed on a page Kide draws, and locked where the administrator decides") {
            val root = tempdir()
            val archives = PluginArchives.create()
            val shared = tempdir().enforcing(name = SETTINGS_FILE, text = "lines: 7\n")
            running(root = root, shared = shared) { application ->
                application.installed(archives)
                val window = application.settingsWindow()
                val links = application.router.links
                val target = LinkTarget.Window(window.id)
                val opened = links.open(text = "/settings/plugins/com.davils.note", target = target)
                opened.isSuccess shouldBe true
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(router = application.router, window = window, shell = EngineShell())
                        }
                    }
                    awaitCount(text = "It stays on top.", count = 1)
                    onNode(hasText("7")).assertIsNotEnabled()
                    onNode(hasSetTextAction() and hasText("first")).performTextReplacement("second")
                    onNode(isToggleable()).performClick()
                    onNodeWithText("Small").performClick()
                    onNodeWithText("Large").performClick()
                    val file = root.configFile(SETTINGS_FILE)
                    awaitCount(text = "Apply", count = 1)
                    file.isFile shouldBe false
                    onNodeWithText("Apply").performClick()
                    waitUntil(timeoutMillis = PATIENCE) {
                        val written = file.takeIf(File::isFile)?.readText()
                        val text = written.orEmpty()
                        listOf("second", "isPinned: true", "Large").all { part -> part in text }
                    }
                }
            }
        }

        test("are found by the search and stand in the dropdown of the plugins") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.installed(archives)
                val window = application.settingsWindow()
                runComposeUiTest {
                    setContent {
                        ApplicationThemeProvider(theme = Theme.dark()) {
                            WindowContent(router = application.router, window = window, shell = EngineShell())
                        }
                    }
                    awaitCount(text = "Plugins", count = 1)
                    onNodeWithContentDescription("Search settings").performTextInput("pinned")
                    awaitCount(text = "Pinned", count = 2)
                    onAllNodes(hasText("Lines")).fetchSemanticsNodes().size shouldBe 0
                    onNodeWithText("It stays on top.").assertExists()
                }
            }
        }
    }
})
