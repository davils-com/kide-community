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

package com.davils.kide.sdk.core.terminal

import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.service.SHELF
import com.davils.kide.sdk.core.fixture.service.Shelf
import com.davils.kide.sdk.core.fixture.service.shelf
import com.davils.kide.sdk.core.fixture.terminal.Counter
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kide.sdk.core.plugin.PluginBuilder
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.service.service
import com.davils.kiro.translation.core.message.Message
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Duration.Companion.seconds

private const val TERMINALS: String = "kide.terminals"

private const val SECRET: String = "make secret"

private const val CODE: Int = 3

private const val PSQL: String = "/usr/bin/psql"

private val PATIENCE = 5.seconds

private val TITLE: Message = Message.of("Title")

private val PROJECT: Project = Project(name = "Nori", root = Path.parse("project-1://"))

private val REFUSED: Map<String, PluginBuilder<Shelf>.() -> Unit> = mapOf(
    "adds to the terminals once" to { repeat(2) { terminals { } } },
    "offers the terminals once" to { terminals { repeat(2) { offer { _ -> Counter(0) } } } },
    "lower-case letters" to { terminals { snippet(id = "Big", title = TITLE, text = "a") } },
    "already added" to { terminals { repeat(2) { snippet(id = "one", title = TITLE, text = "a") } } },
    "names its program" to { terminals { profile(id = "one", title = TITLE, program = " ") } },
    "single line" to { terminals { snippet(id = "one", title = TITLE, text = "a\nb") } },
)

class TerminalsTest : FunSpec({
    context("the terminals of Kide") {
        test("are opened through the plugin that offers them") {
            val counter = Counter(CODE)
            hosted(root = tempdir()) { navigation ->
                val shelf = navigation.shelf(TERMINALS) { terminals { offer { _ -> counter } } }
                val terminals = shelf.plugin.service<Terminals>()
                val opened = terminals.open(PROJECT, TerminalRequest(command = SECRET))
                opened.shouldNotBeNull()
                opened.end() shouldBe CODE
                counter.requests.single().command shouldBe SECRET
                val _ = navigation.unload(AddonId(SHELF))
                terminals.open(PROJECT, TerminalRequest()).shouldBeNull()
            }
        }

        test("take what plugins add, as long as these run") {
            hosted(root = tempdir()) { navigation ->
                val chosen = mutableListOf<String>()
                val shelf = navigation.shelf(TERMINALS) {
                    terminals {
                        profile(id = "db", title = TITLE, program = PSQL, arguments = listOf("-q"))
                        snippet(id = "log", title = TITLE, text = "git log", isStarted = true)
                        link(id = "issue", pattern = Regex("#\\d+")) { _, text -> chosen += text }
                    }
                }
                val additions = shelf.plugin.service<TerminalAdditions>()
                eventually(PATIENCE) {
                    additions.all.value.map(TerminalAddition::toString) shouldContainExactly
                        listOf("Profile($SHELF.db)", "Snippet($SHELF.log)", "Link($SHELF.issue)")
                }
                val links = additions.all.value.filterIsInstance<TerminalAddition.Link>()
                links.single().open("#1")
                chosen shouldContainExactly listOf("#1")
                "$additions" shouldBe "TerminalExchange(additions=3)"
                val _ = navigation.unload(AddonId(SHELF))
                eventually(PATIENCE) { additions.all.value.shouldBeEmpty() }
                links.single().open("#2")
                chosen shouldContainExactly listOf("#1")
            }
        }

        test("need their capability") {
            hosted(root = tempdir()) { navigation ->
                val _ = navigation.shelf {
                    val denied = shouldThrow<IllegalArgumentException> { terminals { } }
                    denied.message shouldContain TERMINALS
                }
                val _ = navigation.unload(AddonId(SHELF))
                val shelf = navigation.shelf {}
                val refused = shouldThrow<IllegalStateException> { shelf.plugin.service<Terminals>() }
                refused.message shouldContain TERMINALS
            }
        }
    }

    context("what a plugin says about a terminal") {
        REFUSED.forEach { [reason, describe] ->
            test("is refused: $reason") {
                hosted(root = tempdir()) { navigation ->
                    val _ = navigation.shelf(TERMINALS) {
                        val refused = shouldThrow<IllegalArgumentException> { describe() }
                        refused.message shouldContain reason
                    }
                }
            }
        }

        test("is a command of one line that no text shows") {
            shouldThrow<IllegalArgumentException> { TerminalRequest(command = "a\rb") }
            val request = TerminalRequest(name = "Build", command = SECRET, isStarted = true, folder = "/work")
            "$request" shouldBe "TerminalRequest(hasCommand=true, isStarted=true)"
            "$request" shouldNotContain SECRET
        }
    }
})
