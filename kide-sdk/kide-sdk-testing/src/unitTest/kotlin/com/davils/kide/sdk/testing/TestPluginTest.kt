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

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.sdk.core.plugin.PluginData
import com.davils.kide.sdk.core.secret.SecretFailure
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.testing.fixture.EchoPlugin
import com.davils.kide.sdk.testing.fixture.EchoRoute
import com.davils.kide.sdk.testing.fixture.EchoToolRoute
import com.davils.kore.core.outcome.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val WORDS: String = "word: hello\n"

private const val ECHO: String = "Echo"
private const val FILE: String = "src/a.txt"
private const val WORD: String = "echo"
private const val HELLO: String = "hello"
private const val SHOW: String = "Show"
private const val SPEAK: String = "Speak"
private val PATIENCE: Duration = 5.seconds
private val PAUSE: Duration = 10.milliseconds

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOf(text: String): Int {
    val found = onAllNodesWithText(text)
    return found.fetchSemanticsNodes().size
}

@OptIn(ExperimentalTestApi::class)
class TestPluginTest : FunSpec({
    context("a plugin in a test") {
        test("runs with its defaults, its page and its files") {
            testPlugin(EchoPlugin()) {
                state.word shouldBe WORD
                state.keep() shouldBe WORD
                open(EchoRoute) shouldBe true
            }
        }

        test("finds the files of its data on the disk") {
            testPlugin(EchoPlugin()) {
                val _ = state.keep()
                val folder = services.service<PluginData>().folder.shouldNotBeNull()
                File(folder, "word.txt").readText() shouldBe WORD
            }
        }

        test("takes the settings of the test") {
            testPlugin(EchoPlugin(), settings = WORDS) {
                state.word shouldBe HELLO
                state.keep() shouldBe HELLO
            }
        }

        test("takes settings an earlier version of the plugin wrote") {
            listOf(WORDS, "\$version: 1\nword: hello\n", "\$version: 2\nphrase: hello\n").forEach { text ->
                testPlugin(EchoPlugin(), settings = text) { state.word shouldBe HELLO }
            }
        }

        test("checks that no settings of an earlier version are lost") {
            testPlugin(EchoPlugin()) { configurations.verify() }
        }

        test("starts with its defaults when its settings are broken") {
            listOf("word: [", "word: { a: 1 }").forEach { broken ->
                testPlugin(EchoPlugin(), settings = broken) { state.word shouldBe WORD }
            }
        }

        test("shows its tool window with a badge and buttons of its own") {
            testPlugin(EchoPlugin()) {
                open(EchoToolRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil { countOf("0 so far") == 1 }
                    onNodeWithText("Speak up").performClick()
                    waitUntil { countOf("1 so far") == 1 }
                    waitUntil { countOf("1") == 1 }
                }
                unload() shouldBe true
            }
        }

        test("tells the user something") {
            testPlugin(EchoPlugin()) {
                state.speak()
                val shown = withTimeout(PATIENCE) { notices.first { found -> found.isNotEmpty() } }
                val [notice] = shown
                notice.route shouldBe EchoToolRoute
                "$notice" shouldBe "Notice(level=Info, hasRoute=true)"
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

        test("keeps its secrets in memory") {
            testPlugin(EchoPlugin()) {
                val secrets = services.service<Secrets>()
                secrets.read(WORD) { } shouldBe Outcome.Failure(SecretFailure.NotFound)
                secrets.write(name = WORD, secret = HELLO.toCharArray()) shouldBe Outcome.Success(Unit)
                secrets.read(WORD) { secret -> secret.concatToString() } shouldBe Outcome.Success(HELLO)
                secrets.delete(WORD) shouldBe Outcome.Success(true)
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
                state.projects.folderOf(first).orEmpty() shouldEndWith first.root.scheme.value
                closeProject(second) shouldBe true
                state.projects.folderOf(second) shouldBe null
                closeProject(second) shouldBe false
                state.projects.focused.value shouldBe first
            }
        }

        test("remembers something for each project") {
            testPlugin(EchoPlugin()) {
                val first = openProject("Nori")
                val second = openProject("Kasse")
                state.remembered(first) shouldBe ""
                state.remember(project = first, word = WORD) shouldBe true
                state.remembered(first) shouldBe WORD
                state.remembered(second) shouldBe ""
            }
        }

        test("creates a project from its template") {
            testPlugin(EchoPlugin(), settings = WORDS) {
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
