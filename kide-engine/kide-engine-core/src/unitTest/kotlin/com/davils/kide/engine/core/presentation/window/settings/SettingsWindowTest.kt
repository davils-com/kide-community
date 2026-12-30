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

package com.davils.kide.engine.core.presentation.window.settings

import com.davils.kide.engine.core.fixture.draft.draftPage
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowOrigin
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow

class SettingsWindowTest : FunSpec({
    context("the settings window") {
        test("opens over the window it was opened from and never keeps its place") {
            val page = draftPage(MutableStateFlow(LeaveDecision.Leave))
            val window = settingsWindow(page) { error("nobody opens the window") }

            window.instances shouldBe WindowInstances.Single
            window.origin shouldBe WindowOrigin.Parent
            window.memory shouldBe WindowMemory.Forget
        }
    }
})
