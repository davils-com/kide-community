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

package com.davils.kide.engine.core.presentation.settings.controller.plugin

import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.mock.PluginMock
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.fixture.PingCandidate
import com.davils.kide.engine.core.fixture.PingRecord
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import java.io.File

private fun controllerOf(source: PluginMock, scope: CoroutineScope): PluginsController =
    PluginsController(repository = PluginRepository(source), scope = scope)

private const val ARCHIVE: String = "ping.jar"

private fun File.dropped(name: String): TransferFile {
    val file = resolve(name)
    file.writeText("content")
    return transferFile(file.toPath())
}

class PluginsControllerTest : FunSpec({
    context("a dropped file") {
        test("is offered and installed once the user confirms it") {
            val root = tempdir()
            scoped { scope ->
                val controller = controllerOf(PluginMock(candidate = Outcome.Success(PingCandidate)), scope)
                controller.offer(listOf(root.dropped(ARCHIVE))) shouldBe true
                val offered = controller.state.first { state -> state.offer != null }
                val offer = offered.offer.shouldNotBeNull()
                offer.candidate.name shouldBe "Ping"
                offered.plugins shouldBe emptyList()
                controller.install()
                val installed = controller.state.first { state -> state.plugins.isNotEmpty() }
                installed.offer shouldBe null
            }
        }

        test("is not taken when it is no archive or not the only one") {
            val root = tempdir()
            scoped { scope ->
                val controller = controllerOf(PluginMock(candidate = Outcome.Success(PingCandidate)), scope)
                val archive = root.dropped(ARCHIVE)
                controller.offer(listOf(root.dropped("ping.txt"))) shouldBe false
                controller.offer(listOf(archive, archive)) shouldBe false
                controller.offer(emptyList()) shouldBe false
                val state = controller.state.value
                state.isBusy shouldBe false
            }
        }

        test("is refused with its reason") {
            val root = tempdir()
            scoped { scope ->
                val controller = controllerOf(PluginMock(), scope)
                controller.offer(listOf(root.dropped(ARCHIVE))) shouldBe true
                val refused = controller.state.first { state -> state.refusal != null }
                refused.refusal shouldBe Refusal(RefusalReason.NoPlugin)
                refused.offer shouldBe null
            }
        }

        test("is refused when it is gone before it is read") {
            val root = tempdir()
            scoped { scope ->
                val controller = controllerOf(PluginMock(candidate = Outcome.Success(PingCandidate)), scope)
                controller.offer(listOf(transferFile(root.resolve("gone.jar").toPath()))) shouldBe true
                val refused = controller.state.first { state -> state.refusal != null }
                refused.refusal shouldBe Refusal(RefusalReason.Unreadable)
            }
        }
    }

    context("an installed plugin") {
        test("is switched off and removed once the user confirms it") {
            scoped { scope ->
                val controller = controllerOf(PluginMock(plugins = listOf(PingRecord)), scope)
                val shown = controller.state.value
                val plugin = shown.plugins.single()
                controller.enable(plugin = plugin, isEnabled = false)
                val _ = controller.state.first { state -> state.plugins.none { found -> found.isEnabled } }
                controller.leave(plugin)
                controller.dismiss()
                controller.uninstall(isErasing = true)
                val kept = controller.state.value
                kept.plugins.size shouldBe 1
                controller.leave(plugin)
                controller.uninstall(isErasing = false)
                val _ = controller.state.first { state -> state.plugins.isEmpty() }
            }
        }

        test("stays when it cannot be removed, and tells why") {
            scoped { scope ->
                val fault = PluginFault(FaultKind.StillNeeded, plugins = listOf("com.acme.tool"))
                val controller = controllerOf(PluginMock(plugins = listOf(PingRecord), fault = fault), scope)
                val shown = controller.state.value
                controller.leave(shown.plugins.single())
                controller.uninstall(isErasing = true)
                val state = controller.state.first { state -> state.refusal != null }
                state.refusal shouldBe Refusal(RefusalReason.StillNeeded, plugins = listOf("com.acme.tool"))
                state.plugins.size shouldBe 1
            }
        }

        test("is not touched where nothing was asked") {
            scoped { scope ->
                val controller = controllerOf(PluginMock(plugins = listOf(PingRecord)), scope)
                controller.install()
                controller.uninstall(isErasing = true)
                val state = controller.state.value
                state.isBusy shouldBe false
                state.plugins.size shouldBe 1
            }
        }
    }
})
