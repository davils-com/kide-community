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

package com.davils.kide.plugin.terminal.search

import com.davils.kide.plugin.terminal.fixture.PaneBench
import com.davils.kide.plugin.terminal.fixture.paneOf
import com.davils.kiro.platform.terminal.search.TerminalQuery
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val WORD: String = "alpha"

private val TEXT: String = listOf(WORD, "beta", WORD, "gamma").joinToString(separator = "\r\n")

private const val LAST: Long = 3

private val ALPHA: TerminalQuery = TerminalQuery(WORD)

private suspend fun PaneBench.looked(query: TerminalQuery): Boolean {
    pane.search.look(query)
    return pane.search.find(query, LAST)
}

class PaneSearchTest : FunSpec({
    test("finds the newest place first and goes round") {
        val bench = paneOf(TEXT)
        val search = bench.pane.search
        bench.looked(ALPHA) shouldBe true
        search.ranges.map { range -> range.start.line } shouldBe listOf(0L, 2L)
        search.place shouldBe 2
        search.turn(-1)?.run { start.line } shouldBe 0L
        search.turn(-1)?.run { start.line } shouldBe 2L
        "$search" shouldBe "PaneSearch(found=2)"
    }

    test("keeps its place when more output comes") {
        val bench = paneOf(TEXT)
        val search = bench.pane.search
        val _ = bench.looked(ALPHA)
        val _ = search.turn(-1)
        bench.say("\r\n$WORD")
        bench.looked(ALPHA) shouldBe false
        search.ranges.size shouldBe LAST.toInt()
        search.place shouldBe 1
    }

    test("shows nothing for what is not there, not valid or no longer asked") {
        val bench = paneOf(TEXT)
        val search = bench.pane.search
        bench.looked(TerminalQuery("delta")) shouldBe false
        bench.looked(TerminalQuery(text = "(", isPattern = true)) shouldBe false
        search.turn(1).shouldBeNull()
        val _ = bench.looked(ALPHA)
        search.find(TerminalQuery("beta"), LAST) shouldBe false
        search.ranges.size shouldBe 2
        search.look(null)
        search.ranges.shouldBeEmpty()
        search.query.value.shouldBeNull()
    }
})
