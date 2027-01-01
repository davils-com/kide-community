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

package com.davils.kide.plugin.terminal.mode

import com.davils.kide.plugin.terminal.fixture.PaneBench
import com.davils.kide.plugin.terminal.fixture.paneOf
import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val SECOND: String = "three four"

private const val WORDS: String = "one two\r\n$SECOND"

private fun PaneBench.marking(line: Long = 0, column: Int = 0): PaneBench {
    pane.steer(MarkMode(pane, TerminalPlace(line = line, column = column)))
    return this
}

private fun PaneBench.type(signs: String): PaneBench {
    signs.forEach { sign -> pane.mode?.take(ModeKey(key = null, sign = "$sign")) }
    return this
}

private fun PaneBench.press(vararg keys: TerminalKey): PaneBench {
    keys.forEach { key -> pane.mode?.take(ModeKey(key = key, sign = "")) }
    return this
}

private suspend fun PaneBench.copied(): String {
    val wish = wish()
    pane.mode.shouldBeNull()
    val copy = wish.shouldBeInstanceOf<PaneWish.Copy>()
    return copy.text
}

private suspend fun copying(signs: String, line: Long = 0, column: Int = 0): String {
    val bench = paneOf(WORDS).marking(line = line, column = column)
    bench.type(signs)
    return bench.copied()
}

class MarkModeTest : FunSpec({
    test("copies what lies between two places") {
        copying(" \$y") shouldBe "one two"
        copying("vlly") shouldBe "one"
        copying(signs = "vky", line = 1, column = 4) shouldBe "two\nthree"
    }

    test("copies a rectangle") {
        copying("rlljy") shouldBe "one\nthr"
    }

    test("copies the whole line when nothing is marked") {
        copying("jy") shouldBe SECOND
        copying("vvjy") shouldBe SECOND
    }

    test("listens to the keys as well as to the signs") {
        val bench = paneOf(WORDS).marking()
        bench.type("v").press(TerminalKey.Right, TerminalKey.Right, TerminalKey.Enter)
        bench.copied() shouldBe "one"
    }

    test("goes from word to word") {
        copying("wv\$y") shouldBe "two"
        copying(signs = "vby", column = 6) shouldBe "two"
        copying(signs = "vby", column = 4) shouldBe "one t"
        copying("lwvhy") shouldBe " t"
    }

    test("goes to the edges of the line, the page and the history") {
        val lines = (1..9).joinToString(separator = "\r\n") { number -> "line $number" }
        val bench = paneOf(lines).marking(line = 8)
        bench.press(TerminalKey.PageUp).type("g")
        bench.press(TerminalKey.End, TerminalKey.Home, TerminalKey.PageDown)
        bench.screen.top shouldBe 0L
        bench.press(TerminalKey.Up, TerminalKey.Down).type("G")
        bench.screen.top shouldBe bench.screen.bottom
        bench.type("0y")
        bench.copied() shouldBe "line 9"
    }

    test("shows its place and says the line it came to") {
        val bench = paneOf(WORDS).marking()
        val mode = bench.pane.mode.shouldNotBeNull()
        bench.type("j")
        bench.pane.view.announcement shouldBe SECOND
        val mark = mode.marksOn(bench.screen).single()
        mark.row shouldBe 1
        mark.kind shouldBe ScreenMarkKind.CurrentMatch
    }

    test("ends without copying") {
        listOf("q", "").forEach { sign ->
            val bench = paneOf(WORDS).marking()
            bench.type("v$sign").press(TerminalKey.Escape)
            bench.pane.mode.shouldBeNull()
            bench.selected.shouldBeNull()
        }
    }
})
