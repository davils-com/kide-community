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
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.process.jvm
import com.davils.kiro.application.testing.testApplication
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.knot.testing.RecordingShutdownRuntime
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first

private val Broken = createAddon<String>(id = "com.acme.broken") { start { error("broken") } }

class ExitsTest : FunSpec({
    context("the exit code of a run") {
        test("is a success after a clean shutdown, although the process is given back by then") {
            scoped { scope ->
                val application = testApplication(scope) {
                    kaddon { install(Process) { jvm(RecordingShutdownRuntime()) } }
                }
                val code = scope.async { application.runToExit() }
                application.host.state.first { state -> state == HostState.Running }
                application.stop().isClean shouldBe true
                application.process shouldBe null
                code.await() shouldBe ExitCode.SUCCESS
            }
        }

        test("is a failure when the application does not start") {
            scoped { scope ->
                val application = testApplication(scope) { kaddon { install(Broken) } }
                application.runToExit() shouldBe ExitCode.FAILURE
            }
        }
    }
})
