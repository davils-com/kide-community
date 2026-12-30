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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.plugin.AddingPlugin
import com.davils.kide.engine.core.fixture.plugin.FragilePlugin
import com.davils.kide.engine.core.fixture.pluginPages
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.awaitText
import com.davils.kide.engine.core.fixture.project.awaitWindows
import com.davils.kide.engine.core.fixture.project.contributions
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.project.stateOf
import com.davils.kide.engine.core.fixture.project.viewOf
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.fixture.told
import com.davils.kide.engine.core.presentation.window.project.PROJECT_WINDOW
import com.davils.kide.sdk.core.notice.NoticeLevel
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.Application
import com.davils.kiro.ui.components.docking.layout.DockTarget
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.io.File

private const val FRAGILE: String = "com.davils.fragile"
private const val ADDING: String = "com.davils.adding"
private const val NOTE: String = "/plugins/com.davils.note/note"
private const val PAGE: String = "/plugins/com.davils.fragile/page"
private const val TOOL: String = "/plugins/com.davils.fragile/tool"

private suspend fun Application.openAll(work: File, vararg links: String): WindowHandle {
    val archives = PluginArchives.create()
    val fragile = archives.unsigned(id = FRAGILE, entry = FragilePlugin::class)
    listOf(archives.unsigned(), fragile).forEach { archive ->
        plugins.install(archive = archives.signed(archive), isTrusting = true) shouldBe null
    }
    val window = createProject(name = "Nori", location = work, start = finishOnboarding())
    val addons = host.addons
    val router = addons.find(Navigation).shouldNotBeNull()
    links.forEach { link ->
        val opened = router.links.open(text = link, target = LinkTarget.Window(window.id))
        opened.isSuccess shouldBe true
    }
    return window
}

@OptIn(ExperimentalTestApi::class)
private fun Application.crash(window: WindowHandle, text: String) {
    val failure = shouldThrow<IllegalStateException> {
        showWindow(window) {
            awaitText("$text 0")
            onNodeWithText("$text 0").performClick()
            waitForIdle()
        }
    }
    pluginPages.recover(window = window, failure = failure) shouldBe WindowRecovery.Rebuild
}

@OptIn(ExperimentalTestApi::class)
private fun Application.reload(window: WindowHandle, text: String) {
    showWindow(window) {
        awaitText("Reload")
        onNodeWithText("Reload").performClick()
        awaitText("$text 1")
    }
}

private fun Application.crashes(): List<String?> {
    val crashes = told.filter { notice -> notice.level == NoticeLevel.Error }
    return crashes.map { notice -> notice.plugin }
}

class ViewCrashTest : FunSpec({
    context("a view of a plugin that crashes") {
        test("goes alone as a tab, is told and comes back when it is loaded again") {
            running(tempdir()) { application ->
                val window = application.openAll(tempdir(), NOTE, PAGE)
                val note = window.stateOf(NOTE)
                application.crash(window = window, text = "Page")
                val _ = window.stateOf(PAGE).shouldBeInstanceOf<WorkspaceViewState.Failed>()
                window.stateOf(NOTE) shouldBe note
                application.crashes() shouldBe listOf(FRAGILE)
                application.reload(window = window, text = "Page")
                val _ = window.stateOf(PAGE).shouldBeInstanceOf<WorkspaceViewState.Open>()
            }
        }

        test("goes alone as a tool window") {
            running(tempdir()) { application ->
                val window = application.openAll(tempdir(), NOTE, TOOL)
                val note = window.stateOf(NOTE)
                application.crash(window = window, text = "Tool")
                window.stateOf(NOTE) shouldBe note
                application.crashes() shouldBe listOf(FRAGILE)
                application.reload(window = window, text = "Tool")
            }
        }

        test("goes before anything plugins add to other pages when nobody knows what crashed") {
            running(tempdir()) { application ->
                val window = application.openAll(tempdir(), NOTE, PAGE)
                val archives = PluginArchives.create()
                val adding = archives.unsigned(id = ADDING, entry = AddingPlugin::class, capabilities = "kide.pages")
                application.plugins.install(archive = archives.signed(adding), isTrusting = true) shouldBe null
                val added = application.contributions.current()
                val unknown = IllegalStateException("Unknown")
                application.pluginPages.recover(window = window, failure = unknown) shouldBe WindowRecovery.Rebuild
                val _ = window.stateOf(PAGE).shouldBeInstanceOf<WorkspaceViewState.Failed>()
                application.contributions.current() shouldBe added
                application.pluginPages.recover(window = window, failure = unknown) shouldBe WindowRecovery.Rebuild
                application.contributions.current() shouldBe emptyList()
            }
        }

        test("goes alone in a window of its own, and the project does not notice") {
            running(tempdir()) { application ->
                val window = application.openAll(tempdir(), NOTE, PAGE)
                val page = window.viewOf(PAGE).id
                val workspace = window.workspace.shouldNotBeNull()
                workspace.change { layout -> layout.move(view = page, target = DockTarget.Window()) } shouldBe true
                val open = application.awaitWindows(PROJECT_WINDOW, PROJECT_WINDOW)
                val part = open.first { found -> found.part != null }
                application.crash(window = part, text = "Page")
                application.showWindow(window) { awaitText("first") }
                application.reload(window = part, text = "Page")
            }
        }
    }
})
