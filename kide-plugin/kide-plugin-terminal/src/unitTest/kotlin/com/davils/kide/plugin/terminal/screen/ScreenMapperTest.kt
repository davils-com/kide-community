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

package com.davils.kide.plugin.terminal.screen

import androidx.compose.ui.graphics.Color
import com.davils.kide.plugin.terminal.picture.PictureBook
import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.ui.terminal.screen.LineScale
import com.davils.kiro.ui.terminal.screen.ScreenBadgeKind
import com.davils.kiro.ui.terminal.screen.ScreenCursorShape
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.screen.UnderlineLook
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val CSI: String = "\u001B["

private const val MARK: String = "\u001B]133;"

private val DARK: TerminalPalette = TerminalPalette.Dark

private const val REST: Int = 6

private fun terminalOf(text: String): Terminal {
    val terminal = Terminal(size = TerminalSize(columns = 10, rows = 4))
    terminal.feed(text.encodeToByteArray())
    return terminal
}

private fun screenOf(text: String): TerminalScreen {
    val frame = terminalOf(text).frame()
    return ScreenMapper.screenOf(frame = frame, colors = ScreenMapper.colorsOf(frame), book = PictureBook())
}

private fun firstLine(text: String): ScreenLine = screenOf(text).lines.first()

private fun firstRun(text: String): ScreenRun = firstLine(text).runs.first()

class ScreenMapperTest : FunSpec({
    context("the text of a line") {
        test("is one run as long as it looks the same") {
            val line = firstLine("ab${CSI}1mcd${CSI}me")
            line.runs.map(ScreenRun::text) shouldBe listOf("ab", "cd", "e".padEnd(REST))
            line.runs.map(ScreenRun::columns) shouldBe listOf(2, 2, REST)
            firstLine("").runs shouldBe emptyList()
        }

        test("has wide and composed characters alone") {
            val line = firstLine("a漢e\u0301b")
            val clusters = line.runs.filter(ScreenRun::isCluster)
            clusters.map(ScreenRun::text) shouldBe listOf("漢", "e\u0301")
            clusters.map(ScreenRun::columns) shouldBe listOf(2, 1)
        }

        test("does not hold what the program hides") {
            firstLine("${CSI}8msecret${CSI}m!").text.trim() shouldBe "!"
        }

        test("can be larger") {
            val screen = screenOf("\u001B#3up\r\n\u001B#4up\r\n\u001B#6wide")
            val scales = screen.lines.map(ScreenLine::scale)
            scales shouldBe listOf(LineScale.UpperHalf, LineScale.LowerHalf, LineScale.Wide, LineScale.Single)
        }
    }

    context("the look of a cell") {
        test("has its styles") {
            val look = firstRun("${CSI}1;3;5;9;53;4:3;58:5:1mx").look
            val styles = listOf(look.isBold, look.isItalic, look.isBlinking, look.isStruck, look.isOverlined)
            styles.distinct() shouldBe listOf(true)
            look.underline shouldBe UnderlineLook.Curly
            look.underlineColor shouldBe colorOf(DARK.indexed(1))
        }

        test("leaves the usual colors to the view") {
            val look = firstRun("x").look
            look.foreground shouldBe Color.Unspecified
            look.background shouldBe Color.Unspecified
        }

        test("swaps its colors when it is inverse") {
            val plain = firstRun("${CSI}7mx").look
            plain.foreground shouldBe colorOf(DARK.background)
            plain.background shouldBe colorOf(DARK.foreground)
            val colored = firstRun("${CSI}7;31;42mx").look
            colored.foreground shouldBe colorOf(DARK.indexed(2))
            colored.background shouldBe colorOf(DARK.indexed(1))
        }

        test("is weaker when it is faint") {
            val faint = firstRun("${CSI}2;31mx").look.foreground
            faint shouldNotBe colorOf(DARK.indexed(1))
            faint shouldNotBe Color.Unspecified
        }
    }

    context("the screen") {
        test("has the cursor as long as it shows") {
            val [cursor] = screenOf("a漢${CSI}1;2H${CSI}5 q").cursors
            listOf(cursor.column, cursor.row, cursor.columns) shouldBe listOf(1, 0, 2)
            cursor.shape shouldBe ScreenCursorShape.Bar
            screenOf("$CSI?25l").cursors shouldBe emptyList()
        }

        test("marks how the commands ended") {
            val done = "${MARK}A\u0007$ ${MARK}B\u0007a${MARK}C\u0007\r\n${MARK}D;0\u0007"
            val failed = "${MARK}A\u0007$ ${MARK}B\u0007b${MARK}C\u0007\r\n${MARK}D;1\u0007"
            val open = "${MARK}A\u0007$ ${MARK}B\u0007c${MARK}C\u0007"
            val badges = screenOf("$done$failed$open").badges
            badges.map { badge -> badge.kind } shouldBe
                listOf(ScreenBadgeKind.Success, ScreenBadgeKind.Failure, ScreenBadgeKind.Open)
            badges.map { badge -> badge.row } shouldBe listOf(0, 1, 2)
            screenOf("${MARK}A\u0007$ ").badges shouldBe emptyList()
        }

        test("marks a command where it was typed when its prompt has several lines") {
            val badges = screenOf("${MARK}A\u0007\r\n~/code\r\n$ ${MARK}B\u0007a${MARK}C\u0007").badges
            badges.map { badge -> badge.row } shouldBe listOf(2)
        }

        test("is reversed as a whole when a program asks for it") {
            val usual = ScreenMapper.colorsOf(terminalOf("").frame())
            val reversed = ScreenMapper.colorsOf(terminalOf("$CSI?5h").frame())
            reversed.background shouldBe usual.foreground
            reversed.foreground shouldBe usual.background
            reversed shouldNotBe usual
            usual shouldBe ScreenMapper.colorsOf(terminalOf("").frame())
            usual.hashCode() shouldBe ScreenMapper.colorsOf(terminalOf("").frame()).hashCode()
            "$usual".startsWith("ScreenColors(") shouldBe true
        }
    }
})
