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

package com.davils.kide.engine.core.app.addon

import com.davils.kaddon.core.HostState
import com.davils.kide.engine.core.fixture.draft.DRAFT
import com.davils.kide.engine.core.fixture.draft.openDraft
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.presentation.main.MainWindow
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.core.Application
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 10.seconds

private fun WindowRouter.names(): List<String> = windows.value.map { window -> window.kind.id }

private suspend fun WindowRouter.close(id: String) {
    val _ = close(windows.value.first { window -> window.kind.id == id })
}

private suspend fun Application.awaitEnd() {
    withTimeout(PATIENCE) { host.state.first { state -> state == HostState.Stopped } }
}

class MainWindowAddonTest : FunSpec({
    context("the main window") {
        test("ends Kide when it closes, whatever else is open") {
            running(tempdir()) { application ->
                val windows = application.openDraft(MutableStateFlow(LeaveDecision.Leave))
                windows.close(MainWindow.id)
                application.awaitEnd()
                windows.names() shouldBe emptyList()
            }
        }

        test("comes back when another window has to stay open") {
            running(tempdir()) { application ->
                val decision = MutableStateFlow(LeaveDecision.Stay)
                val windows = application.openDraft(decision)
                windows.close(MainWindow.id)
                val _ = withTimeout(PATIENCE) { windows.windows.first { open -> open.size == 2 } }
                windows.names() shouldBe listOf(DRAFT, MainWindow.id)
                application.host.state.value shouldBe HostState.Running
                decision.value = LeaveDecision.Leave
                windows.close(MainWindow.id)
                application.awaitEnd()
            }
        }

        test("stays open when another window closes") {
            running(tempdir()) { application ->
                val windows = application.openDraft(MutableStateFlow(LeaveDecision.Leave))
                windows.close(DRAFT)
                windows.names() shouldBe listOf(MainWindow.id)
                application.host.state.value shouldBe HostState.Running
            }
        }

        test("is the parent of a window opened from it, whose place is never recorded") {
            running(tempdir()) { application ->
                val windows = application.openDraft(MutableStateFlow(LeaveDecision.Leave))
                val [main, draft] = windows.windows.value
                main.parent shouldBe null
                draft.parent shouldBe main.id
                val place = WindowGeometry(x = 1, y = 2, width = 300, height = 200)
                windows.reportGeometry(window = draft, geometry = place) shouldBe false
                draft.geometry.value shouldBe null
            }
        }
    }
})
