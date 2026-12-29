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

package com.davils.kide.engine.core.fixture.draft

import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.navigation.Destinations
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.WindowKinds
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal const val DRAFT: String = "draft"

private val PATIENCE: Duration = 10.seconds

private val PAUSE: Duration = 20.milliseconds

internal fun draftPage(decision: StateFlow<LeaveDecision>): Destination<DraftRoute, DraftController> =
    destination(id = DRAFT, path = DRAFT) {
        decode { DraftRoute }
        title { _ -> "Draft" }
        controller { context ->
            val _ = context.leaveGuard { decision.value }
            DraftController()
        }
        content { _ -> }
    }

private fun draftWindow(page: Destination<DraftRoute, *>): WindowKind<NoController> = windowKind(id = DRAFT) {
    onLastClosed = LastWindowPolicy.KeepRunning
    start(page, DraftRoute)
}

internal suspend fun Application.openDraft(decision: StateFlow<LeaveDecision>): WindowRouter {
    val page = draftPage(decision)
    val window = draftWindow(page)
    val addon = createAddon(id = "com.davils.kide.draft") {
        extend(Destinations, page)
        extend(WindowKinds, window)
        start { }
    }
    host.load(addon).failureOrNull() shouldBe null
    val addons = host.addons
    val windows = addons.find(Navigation).shouldNotBeNull().windows
    val _ = withTimeout(PATIENCE) { windows.windows.first { open -> open.isNotEmpty() } }
    withTimeout(PATIENCE) {
        while (windows.open(window) !is WindowOpenResult.Opened) delay(PAUSE)
    }
    return windows
}
