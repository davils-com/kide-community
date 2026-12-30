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
import com.davils.kide.engine.core.domain.model.plugin.PluginStatus
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.installed
import com.davils.kide.engine.core.fixture.plugin.AddingPlugin
import com.davils.kide.engine.core.fixture.plugin.CrashingPlugin
import com.davils.kide.engine.core.fixture.pluginSource
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.contributions
import com.davils.kide.engine.core.fixture.project.countOf
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.showWindow
import com.davils.kide.engine.core.fixture.running
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.core.Application
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

private const val ADDING: String = "com.davils.adding"
private const val CRASHING: String = "com.davils.crashing"

private val Application.pages: PluginPages
    get() = PluginPages(findContributions = { contributions }, findPlugins = { pluginSource })

private fun Application.adding(): List<String> {
    val shown = contributions.current().map { contribution -> contribution.injection.plugin }
    return shown.distinct()
}

private suspend fun Application.addBoth(archives: PluginArchives) {
    val adding = archives.unsigned(id = ADDING, entry = AddingPlugin::class, capabilities = "kide.pages")
    val crashing = archives.unsigned(id = CRASHING, entry = CrashingPlugin::class)
    listOf(adding, crashing).forEach { archive ->
        plugins.install(archive = archives.signed(archive), isTrusting = true) shouldBe null
    }
}

@OptIn(ExperimentalTestApi::class)
class PluginPagesTest : FunSpec({
    context("a window that fails because of what a plugin adds") {
        test("comes back without that plugin until it is switched on again") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val start = application.finishOnboarding()
                application.addBoth(archives)
                val failure = shouldThrow<IllegalStateException> { application.showWindow(start) { waitForIdle() } }
                application.pages.recover(failure) shouldBe WindowRecovery.Rebuild
                application.adding() shouldBe listOf(ADDING)
                application.showWindow(start) { waitUntil { countOf("0 of 0") == 1 } }
                val crashed = application.plugins.installed.first { plugin -> plugin.id == CRASHING }
                crashed.status shouldBe PluginStatus.Running
                crashed.refusal?.reason shouldBe RefusalReason.Crashed
                listOf(false, true).forEach { isEnabled ->
                    application.plugins.enable(id = CRASHING, isEnabled = isEnabled) shouldBe null
                }
                application.adding() shouldBe listOf(ADDING, CRASHING)
            }
        }
    }

    context("a window that fails for a reason no plugin takes part in") {
        test("comes back once without what the plugins add, and fails then") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.addBoth(archives)
                val failure = IllegalStateException("Unknown")
                application.pages.recover(failure) shouldBe WindowRecovery.Rebuild
                application.adding() shouldBe emptyList()
                application.pages.recover(failure) shouldBe WindowRecovery.Fail
            }
        }
    }
})
