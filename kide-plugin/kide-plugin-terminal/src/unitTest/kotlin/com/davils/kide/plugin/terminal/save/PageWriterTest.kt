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

package com.davils.kide.plugin.terminal.save

import com.davils.kide.plugin.terminal.fixture.paneOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith

private val EXPECTED: List<String> = (1..9).map { number -> "line $number" }

private val LINES: String = EXPECTED.joinToString(separator = "\r\n")

class PageWriterTest : FunSpec({
    test("the text holds the history and the screen") {
        val session = paneOf(LINES).pane.session
        val text = PageWriter.textOf(session)
        text.trimEnd().lines() shouldBe EXPECTED
    }

    test("the page holds every line once") {
        val page = PageWriter.pageOf(paneOf(LINES).pane.session)
        page shouldStartWith "<!DOCTYPE html>"
        val found = Regex("""line \d""").findAll(page)
        found.map(MatchResult::value).toList() shouldBe EXPECTED
    }

    test("the page shows the looks and never runs what a program wrote") {
        val bench = paneOf("\u001B[1;3;4;9;38;2;1;2;3;48;2;4;5;6mrich\u001B[0m <script>\"&")
        val page = PageWriter.pageOf(bench.pane.session)
        page shouldNotContain "<script>"
        page shouldContain "&lt;script&gt;&quot;&amp;"
        listOf(
            "color:#010203",
            "background:#040506",
            "font-weight:bold",
            "font-style:italic",
            "text-decoration:underline line-through",
        ).forEach { style -> page shouldContain style }
    }
})
