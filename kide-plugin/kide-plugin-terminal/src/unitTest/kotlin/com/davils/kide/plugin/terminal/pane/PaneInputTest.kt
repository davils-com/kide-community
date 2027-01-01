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

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import com.davils.kide.plugin.terminal.fixture.PaneBench
import com.davils.kide.plugin.terminal.fixture.paneOf
import com.davils.kide.plugin.terminal.fixture.usualOptions
import com.davils.kide.plugin.terminal.mode.MarkMode
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.input.TerminalPaste
import com.davils.kiro.ui.terminal.input.TerminalGrid
import com.davils.kiro.ui.terminal.input.TerminalPointer
import com.davils.kiro.ui.terminal.input.TerminalPointerKind
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.seconds

private const val CSI: String = "\u001B["

private const val MOUSE: String = "$CSI?1002h$CSI?1006h"

private const val TARGET: String = "https://a.example"

private val LONGEST = 5.seconds

private val CONTROL = PointerKeyboardModifiers(isCtrlPressed = true)

private val SHIFT = PointerKeyboardModifiers(isShiftPressed = true)

private const val FAR: Long = 99

private const val WORD: String = "hello"

private const val WORDS: String = "hello world"

private val NUMBERS: String = listOf("one", "two", "three", "four").joinToString(separator = "\r\n")

private fun pointer(
    kind: TerminalPointerKind,
    column: Int = 0,
    row: Int = 0,
    clicks: Int = 1,
    button: PointerButton? = PointerButton.Primary,
    modifiers: PointerKeyboardModifiers = PointerKeyboardModifiers(),
): TerminalPointer = TerminalPointer(
    kind = kind,
    column = column,
    row = row,
    position = Offset.Zero,
    isSecondHalf = false,
    button = button,
    clicks = clicks,
    modifiers = modifiers,
)

private fun PaneBench.press(column: Int, row: Int = 0, clicks: Int = 1): PaneBench {
    val _ = pane.input.point(pointer(kind = TerminalPointerKind.Press, column = column, row = row, clicks = clicks))
    return this
}

private fun PaneBench.drag(column: Int, row: Int = 0): PaneBench {
    val _ = pane.input.point(pointer(TerminalPointerKind.Drag, column = column, row = row))
    return this
}

private fun PaneBench.release(): PaneBench {
    val _ = pane.input.point(pointer(TerminalPointerKind.Release))
    return this
}

@OptIn(InternalComposeUiApi::class)
private fun PaneBench.key(key: Key): Boolean = pane.input.key(KeyEvent(key = key, type = KeyEventType.KeyDown))

@OptIn(InternalComposeUiApi::class)
private fun PaneBench.sign(key: Key, sign: Char): Boolean {
    val _ = pane.input.key(KeyEvent(key = key, type = KeyEventType.KeyDown, codePoint = sign.code))
    return pane.input.key(KeyEvent(key = Key.Unknown, type = KeyEventType.Unknown, codePoint = sign.code))
}

class PaneInputTest : FunSpec({
    context("selecting with the keyboard") {
        test("takes keys and written signs, and the shell gets none of them") {
            val bench = paneOf(WORDS)
            bench.pane.steer(MarkMode(bench.pane, TerminalPlace(line = 0, column = 0)))
            bench.sign(Key.V, 'v') shouldBe true
            bench.key(Key.DirectionRight) shouldBe true
            bench.pane.input.text("l")
            bench.selected shouldBe "hel"
            bench.key(Key.Escape) shouldBe true
            bench.pane.mode shouldBe null
            bench.process.typed shouldBe ""
        }
    }

    context("selecting") {
        test("by drag takes the cells between and shows them") {
            val bench = paneOf(WORDS)
            bench.press(column = 0).selected shouldBe null
            bench.drag(column = 5).release()
            bench.selected shouldBe WORD
            bench.pane.view.marks shouldBe listOf(ScreenMark(row = 0, columns = 0..4, kind = ScreenMarkKind.Selection))
            bench.press(column = 8)
            bench.drag(column = 6).selected shouldBe "wo"
        }

        test("by two clicks takes a word, by three the line") {
            val bench = paneOf("$WORDS\r\nnext")
            bench.press(column = 7, clicks = 2).selected shouldBe "world"
            bench.drag(column = 1).selected shouldBe WORDS
            bench.release()
            bench.press(column = 7, clicks = 3).selected shouldBe WORDS
        }

        test("goes on with Shift and is a rectangle with Alt") {
            val bench = paneOf("abcd\r\nefgh")
            bench.press(column = 0).drag(column = 2)
            bench.release()
            val extended = pointer(TerminalPointerKind.Press, column = 3, modifiers = SHIFT)
            bench.pane.input.point(extended) shouldBe true
            bench.release().selected shouldBe "abc"
            val alt = PointerKeyboardModifiers(isAltPressed = true)
            bench.pane.input.point(pointer(TerminalPointerKind.Press, column = 1, modifiers = alt)) shouldBe true
            bench.drag(column = 3, row = 1).selected shouldBe "bc\nfg"
        }

        test("scrolls when the pointer leaves the lines") {
            val bench = paneOf(NUMBERS, rows = 2)
            bench.press(column = 3, row = 1).drag(column = 0, row = -1)
            bench.screen.top shouldBe 1
            bench.selected shouldBe "two\nthree\nfou"
        }

        test("copies at once when the user wants it") {
            val bench = paneOf(WORD, options = usualOptions(isCopiedOnSelect = true))
            bench.press(column = 0).release()
            val dragged = bench.press(column = 0).drag(column = 2)
            val _ = dragged.release()
            bench.wish().shouldBeInstanceOf<PaneWish.Copy>().text shouldBe "he"
        }

        test("ends with what is typed") {
            val bench = paneOf(WORD)
            bench.pane.selecting.all()
            bench.pane.mark()
            bench.selected shouldBe WORD
            bench.pane.input.text("x")
            bench.selected shouldBe null
            bench.process.typed shouldBe "x"
            bench.release()
            bench.drag(column = 1).selected shouldBe null
        }
    }

    context("a link") {
        test("shows below the pointer with Control and opens by a click") {
            val bench = paneOf("see $TARGET", columns = 40)
            bench.pane.input.point(pointer(TerminalPointerKind.Move, column = 6, button = null)) shouldBe true
            bench.pane.link shouldBe null
            val over = pointer(kind = TerminalPointerKind.Move, column = 6, button = null, modifiers = CONTROL)
            bench.pane.input.point(over) shouldBe true
            bench.pane.input.point(over) shouldBe true
            bench.pane.link?.target shouldBe TARGET
            bench.pane.view.pointer shouldBe PointerIcon.Hand
            val marks = bench.pane.view.marks
            marks.map(ScreenMark::kind) shouldBe listOf(ScreenMarkKind.Link)
            bench.pane.input.point(pointer(TerminalPointerKind.Press, column = 6, modifiers = CONTROL)) shouldBe true
            bench.wish().shouldBeInstanceOf<PaneWish.Open>().target shouldBe TARGET
            bench.pane.input.point(pointer(TerminalPointerKind.Leave, button = null)) shouldBe true
            bench.pane.link shouldBe null
            bench.pane.view.pointer shouldBe PointerIcon.Text
        }

        test("needs Command on a Mac") {
            val bench = paneOf("see $TARGET", columns = 40, options = usualOptions(isMac = true))
            val command = PointerKeyboardModifiers(isMetaPressed = true)
            listOf(CONTROL to null, command to TARGET).forEach { [modifiers, target] ->
                val over = pointer(kind = TerminalPointerKind.Move, column = 6, button = null, modifiers = modifiers)
                bench.pane.input.point(over) shouldBe true
                bench.pane.link?.target shouldBe target
            }
        }
    }

    context("another button") {
        test("pastes with the middle one, except on a Mac, and leaves the right one to the menu") {
            val bench = PaneBench().start()
            val middle = pointer(TerminalPointerKind.Press, button = PointerButton.Tertiary)
            bench.pane.input.point(middle) shouldBe true
            bench.wish() shouldBe PaneWish.Paste
            bench.pane.input.point(pointer(TerminalPointerKind.Press, button = PointerButton.Secondary)) shouldBe false
        }
    }

    context("a program that wants the mouse") {
        test("hears of it, and Shift keeps it away") {
            val bench = paneOf(MOUSE)
            bench.press(column = 2, row = 1).drag(column = 3, row = 1)
            bench.release()
            bench.process.typed shouldBe "$CSI<0;3;2M$CSI<32;4;2M$CSI<0;1;1m"
            bench.pane.input.point(pointer(TerminalPointerKind.Leave)) shouldBe true
            bench.pane.input.point(pointer(TerminalPointerKind.Press, modifiers = SHIFT)) shouldBe true
            bench.process.typed shouldBe "$CSI<0;3;2M$CSI<32;4;2M$CSI<0;1;1m"
        }

        test("hears the wheel as its buttons") {
            val bench = paneOf(MOUSE)
            bench.pane.input.scroll(2, pointer(TerminalPointerKind.Move))
            bench.pane.input.scroll(-1, pointer(TerminalPointerKind.Move))
            bench.process.typed shouldBe "$CSI<65;1;1M$CSI<65;1;1M$CSI<64;1;1M"
        }
    }

    context("the wheel") {
        test("scrolls the history") {
            val bench = paneOf(NUMBERS, rows = 2)
            bench.pane.input.scroll(-1, pointer(TerminalPointerKind.Move))
            bench.screen.top shouldBe 1
            bench.say("\r\nfive").screen.top shouldBe 1
            bench.pane.input.scrollTo(FAR)
            bench.screen.top shouldBe bench.screen.bottom
            bench.pane.input.scrollTo(0)
            bench.pane.input.text("x")
            bench.screen.top shouldBe bench.screen.bottom
        }

        test("moves the cursor of a program on the whole screen") {
            val bench = paneOf("$CSI?1049h$CSI?1007h")
            bench.pane.input.scroll(2, pointer(TerminalPointerKind.Move))
            bench.pane.input.scroll(-1, pointer(TerminalPointerKind.Move))
            bench.process.typed shouldBe "${CSI}B${CSI}B${CSI}A"
        }
    }

    context("keys") {
        test("write what the program expects") {
            val bench = PaneBench().start()
            bench.key(Key.DirectionUp) shouldBe true
            bench.key(Key.A) shouldBe true
            bench.process.typed shouldBe "${CSI}A"
        }

        test("start the shell again with Enter after its end") {
            val bench = PaneBench().start()
            bench.process.finish(1)
            val state = bench.pane.session.state
            eventually(LONGEST) { state.value.isOver shouldBe true }
            val _ = bench.key(Key.Enter)
            bench.wish() shouldBe PaneWish.Restart
            bench.pane.again()
            bench.starter.processes.size shouldBe 2
            bench.pane.run()
            bench.starter.processes.size shouldBe 2
        }
    }

    context("the view") {
        test("gives the program its size within the bounds") {
            val bench = PaneBench().start()
            bench.pane.input.resize(TerminalGrid(columns = 0, rows = 0, cellWidth = 8, cellHeight = 16))
            val size = TerminalSize(columns = TerminalSize.MIN_COLUMNS, rows = 1, cellWidth = 8, cellHeight = 16)
            bench.process.size shouldBe size
        }

        test("tells of the focus when the program asks for it") {
            val bench = paneOf("$CSI?1004h")
            bench.pane.input.focus(true)
            bench.pane.input.focus(false)
            bench.process.typed shouldBe "${CSI}I${CSI}O"
        }

        test("pastes cleaned text, and empties all but the line of the cursor without a word to the program") {
            val bench = paneOf("old\r\n$CSI?2004h> ")
            bench.pane.paste(TerminalPaste("a\u001Bb"))
            bench.process.typed shouldBe "${CSI}200~ab${CSI}201~"
            bench.pane.clear()
            bench.screen.text.trim() shouldBe ">"
            bench.process.typed shouldBe "${CSI}200~ab${CSI}201~"
        }
    }

    test("what a pane wishes does not show its words") {
        val wishes = listOf(PaneWish.Copy(TARGET), PaneWish.Take(TARGET), PaneWish.Open(TARGET))
        wishes.joinToString() shouldNotContain TARGET
        "${paneOf(TARGET).pane}" shouldNotContain TARGET
    }
})
