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

package com.davils.kide.plugin.terminal.pane

import com.davils.kide.plugin.terminal.fixture.paneOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LAST: Long = 8

private val LINES: String = (1..9).joinToString(separator = "\r\n") { number -> "line $number" }

class PaneBookmarksTest : FunSpec({
    test("a bookmark stands at the line of the cursor, or at the first line that is shown") {
        val bench = paneOf(LINES)
        val bookmarks = bench.pane.bookmarks
        bookmarks.toggle()
        bookmarks.lines shouldBe setOf(LAST)
        bench.pane.scrollTo(0)
        bookmarks.toggle()
        bookmarks.lines shouldBe setOf(0L, LAST)
        bookmarks.toggle()
        bookmarks.lines shouldBe setOf(LAST)
    }

    test("the next and the one before are reached, and nothing beyond them") {
        val bench = paneOf(LINES)
        val bookmarks = bench.pane.bookmarks
        listOf(0L, 2L).forEach { line ->
            bench.pane.scrollTo(line)
            bookmarks.toggle()
        }
        bookmarks.turn(isBack = true)
        bench.screen.top shouldBe 0L
        bookmarks.turn(isBack = true)
        bench.screen.top shouldBe 0L
        bookmarks.turn(isBack = false)
        bench.screen.top shouldBe 2L
    }
})
