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

package com.davils.kide.sdk.testing

import com.davils.kide.sdk.testing.fixture.EchoPlugin
import com.davils.kide.sdk.testing.fixture.EchoRoute
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val ECHO: String = "Echo"
private const val FILE: String = "src/a.txt"
private const val WORD: String = "echo"
private const val HELLO: String = "hello"
private const val SHOW: String = "Show"
private const val SPEAK: String = "Speak"
private val PATIENCE: Duration = 5.seconds
private val PAUSE: Duration = 10.milliseconds

class TestPluginTest : FunSpec({
    context("a plugin in a test") {
        test("runs with its defaults, its page and its files") {
            testPlugin(EchoPlugin()) {
                state.word shouldBe WORD
                state.keep() shouldBe WORD
                open(EchoRoute) shouldBe true
            }
        }

        test("takes the settings of the test") {
            testPlugin(EchoPlugin(), settings = "word: hello\n") {
                state.word shouldBe HELLO
                state.keep() shouldBe HELLO
            }
        }

        test("offers its entry of the tray") {
            testPlugin(EchoPlugin()) {
                tray.labels shouldBe listOf(SPEAK)
                tray.choose(SPEAK) shouldBe true
                state.spoken shouldBe 1
                unload() shouldBe true
                tray.labels shouldBe emptyList()
            }
        }

        test("shares a submenu with its name between several entries of the tray") {
            testPlugin(EchoPlugin(isTalkative = true)) {
                tray.labels.take(2) shouldBe listOf("Echo/Speak", "Echo/Spoken 0 times")
                tray.choose(ECHO, SPEAK) shouldBe true
                tray.labels[1] shouldBe "Echo/Spoken 1 times"
            }
        }

        test("reaches the windows from its entries of the tray") {
            testPlugin(EchoPlugin(isTalkative = true)) {
                val window = navigation.awaitWindows(count = 1).single()
                tray.choose(ECHO, "Speak later") shouldBe true
                withTimeout(PATIENCE) {
                    while (state.spoken == 0) delay(PAUSE)
                }
                tray.choose(ECHO, SHOW) shouldBe true
                navigation.windows shouldBe listOf(window)
                tray.choose(ECHO, "Quit") shouldBe true
                navigation.awaitWindows(count = 0) shouldBe emptyList()
                tray.choose(ECHO, SHOW) shouldBe true
                navigation.awaitWindows(count = 1).single().kind shouldBe window.kind
            }
        }

        test("sees a project while it is open") {
            testPlugin(EchoPlugin()) {
                state.projects.focused.value shouldBe null
                val first = openProject(name = "Nori", files = mapOf(FILE to "a"))
                val second = openProject("Kasse")
                state.projects.open.value shouldBe listOf(first, second)
                state.projects.focused.value shouldBe second
                state.read(project = first, file = FILE) shouldBe "a"
                state.read(project = second, file = FILE) shouldBe null
                closeProject(second) shouldBe true
                closeProject(second) shouldBe false
                state.projects.focused.value shouldBe first
            }
        }

        test("creates a project from its template") {
            testPlugin(EchoPlugin(), settings = "word: hello\n") {
                val project = createProject(template = WORD, name = "Nori")
                state.read(project = project, file = "words/Nori.txt") shouldBe HELLO
                shouldThrow<IllegalStateException> { createProject(template = "absent", name = "Nori") }
            }
        }

        test("goes without a trace") {
            testPlugin(EchoPlugin()) {
                unload() shouldBe true
                unload() shouldBe false
                open(EchoRoute) shouldBe false
                val installed = navigation.host.addons.toString()
                installed shouldNotContain "com.davils.echo"
            }
        }

        test("says why it does not start") {
            val failure = shouldThrow<IllegalStateException> { testPlugin(EchoPlugin(isBroken = true)) { } }
            failure.message shouldContain "The plugin com.davils.echo does not start"
        }
    }
})
