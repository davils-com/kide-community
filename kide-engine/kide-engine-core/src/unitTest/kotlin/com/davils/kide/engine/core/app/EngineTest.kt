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

package com.davils.kide.engine.core.app

import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.Addon
import com.davils.kide.engine.core.app.plugin.enginePlugins
import com.davils.kide.engine.core.fixture.portable
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kide.sdk.core.Sdk
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.desktop.Desktop
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.process.jvm
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.testing.testApplication
import com.davils.knot.testing.RecordingShutdownRuntime
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

private val installed: List<Addon<*, *, *>> = listOf(
    Logging,
    Process,
    FileSystem,
    Config,
    Translation,
    Shortcuts,
    Navigation,
    Desktop,
)

class EngineTest : FunSpec({
    context("the engine") {
        test("is Kide in the version of the SDK it offers, and is not started yet") {
            val engine = engine()
            engine.host.identity.name shouldBe "kide"
            engine.host.identity.version shouldBe Sdk.version
            engine.host.state.value shouldBe HostState.Created
            engine.stop().isClean shouldBe true
        }

        test("runs every addon and stops cleanly") {
            val root = tempdir()
            scoped { scope ->
                val application = testApplication(scope) {
                    kaddon {
                        enginePlugins(process = { jvm(RecordingShutdownRuntime()) }, files = { portable(root) })
                    }
                }
                application.start().failureOrNull() shouldBe null
                application.host.state.value shouldBe HostState.Running
                val addons = application.host.addons
                installed.filter { addon -> addons.find(addon) == null } shouldBe emptyList()
                application.stop().isClean shouldBe true
            }
        }
    }
})
