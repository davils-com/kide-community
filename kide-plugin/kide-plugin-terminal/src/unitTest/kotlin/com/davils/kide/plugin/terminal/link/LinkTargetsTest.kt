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

package com.davils.kide.plugin.terminal.link

import com.davils.kide.plugin.terminal.fixture.FakeAdditions
import com.davils.kide.plugin.terminal.fixture.FakeFiles
import com.davils.kide.plugin.terminal.fixture.FakeOpener
import com.davils.kide.plugin.terminal.fixture.HOME
import com.davils.kide.plugin.terminal.fixture.WORK
import com.davils.kide.plugin.terminal.fixture.factsOf
import com.davils.kide.sdk.core.terminal.TerminalAddition
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TOOL: String = "$WORK/run.sh"

private const val CODE: String = "$WORK/src/Main.kt"

private const val APP: String = "/Applications/Some.app"

private val FILES: FakeFiles = FakeFiles(
    programs = setOf(TOOL, "$WORK/odd.txt"),
    folders = setOf(HOME, WORK, APP),
    texts = mapOf(CODE to "", "$WORK/page.html" to ""),
)

private suspend fun opening(target: String, folder: String? = WORK): FakeOpener {
    val opener = FakeOpener()
    val targets = LinkTargets(facts = factsOf(), files = FILES, opener = opener, additions = FakeAdditions())
    targets.open(target, folder)
    return opener
}

class LinkTargetsTest : FunSpec({
    context("a path") {
        test("opens when it is a folder or a file of a harmless kind") {
            opening("src/Main.kt:3:7").opened shouldBe listOf(CODE)
            opening("./src/Main.kt").opened shouldBe listOf(CODE)
            opening("~/work").opened shouldBe listOf(WORK)
            opening(CODE, folder = null).opened shouldBe listOf(CODE)
        }

        test("is only shown in its folder when opening it could run something") {
            listOf(TOOL, "odd.txt", "page.html", APP).forEach { target ->
                val opener = opening(target)
                opener.opened shouldBe emptyList()
                opener.revealed.size shouldBe 1
            }
        }

        test("does nothing when it is not there") {
            listOf(opening("gone.kt"), opening("src/Main.kt", folder = null)).forEach { opener ->
                opener.opened + opener.revealed shouldBe emptyList()
            }
        }
    }

    test("a text of a plugin is opened by the plugin, also when that fails") {
        val chosen = mutableListOf<String>()
        val link = TerminalAddition.Link(id = "a.issue", pattern = Regex("""#\d+""")) { text ->
            chosen += text
            error("No tracker")
        }
        val targets = LinkTargets(
            facts = factsOf(),
            files = FILES,
            opener = FakeOpener(),
            additions = FakeAdditions(link),
        )
        targets.openAdded("#12")
        targets.openAdded("12")
        chosen shouldBe listOf("#12")
    }
})
