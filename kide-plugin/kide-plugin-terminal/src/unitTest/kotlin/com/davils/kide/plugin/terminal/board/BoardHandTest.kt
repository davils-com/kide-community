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

package com.davils.kide.plugin.terminal.board

import com.davils.kide.plugin.terminal.fixture.BoardBench
import com.davils.kide.plugin.terminal.fixture.FakeProcess
import com.davils.kide.plugin.terminal.fixture.withBoard
import com.davils.kide.plugin.terminal.question.Question
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.transfer.content.transferContent
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first

private const val THREE: Int = 3

private const val HUGE: Int = 1_000

private const val LARGEST: Int = 72

private const val LINES: String = "one\ntwo"

private const val SECRET: String = "secret"

private const val USUAL: Int = 13

private suspend fun BoardBench.opened(): FakeProcess {
    hand.open()
    hand.focused.first() shouldBe state.current?.id
    return run(state.current?.id)
}

private fun BoardBench.hold(text: String) {
    clipboard.content = transferContent { text(text) }
}

private suspend fun BoardBench.agree() {
    val question = checkNotNull(hand.question)
    hand.answered()
    question.agree()
}

class BoardHandTest : FunSpec({
    context("closing") {
        test("asks while a program runs and names it") {
            withBoard {
                val process = opened()
                process.running = "vim"
                hand.close()
                hand.question.shouldBeInstanceOf<Question.Close>().programs shouldBe listOf("vim")
                state.terminals.size shouldBe 1
                agree()
                state.terminals.size shouldBe 0
                process.isStopped shouldBe true
            }
        }

        test("does not ask for a shell that waits, or when the user does not want it") {
            withBoard {
                val _ = opened()
                hand.close()
                state.terminals.size shouldBe 0
                hand.close()
            }
            withBoard(settings = "isCloseAsked: false") {
                opened().running = "vim"
                hand.close(listOf("t1"))
                hand.question.shouldBeNull()
                state.terminals.size shouldBe 0
            }
        }
    }

    context("pasting") {
        test("asks before several lines") {
            withBoard {
                val process = opened()
                hand.paste()
                hold("ls")
                hand.paste()
                process.typed shouldBe "ls"
                hold(LINES)
                hand.paste()
                val question = hand.question.shouldBeInstanceOf<Question.Paste>()
                question.paste.lines shouldBe 2
                process.typed shouldBe "ls"
                agree()
                process.typed shouldBe "lsone\rtwo"
            }
        }

        test("does not ask when the user does not want it") {
            withBoard(settings = "isPasteAsked: false") {
                hand.paste()
                val process = opened()
                hold(LINES)
                hand.paste()
                process.typed shouldBe "one\rtwo"
            }
        }
    }

    context("a program that writes to the clipboard") {
        test("is asked about, one at a time") {
            withBoard {
                hand.take(SECRET)
                hand.take("another")
                hand.question.shouldBeInstanceOf<Question.Take>().text shouldBe SECRET
                clipboard.content.shouldBeNull()
                agree()
                clipboard.content?.text shouldBe SECRET
            }
        }

        test("may or may not without a question as the user decided") {
            withBoard(settings = "clipboard: allow") {
                hand.take(SECRET)
                clipboard.content?.text shouldBe SECRET
            }
            withBoard(settings = "clipboard: forbid") {
                hand.take(SECRET)
                clipboard.content.shouldBeNull()
                hand.question.shouldBeNull()
            }
        }
    }

    context("the terminal in front") {
        test("is copied from, selected and emptied") {
            withBoard {
                hand.copy()
                hand.selectAll()
                hand.clear()
                hand.page(1)
                hand.scroll(isTop = true)
                clipboard.content.shouldBeNull()
                opened().say("old\r\nnew")
                hand.copy()
                clipboard.content.shouldBeNull()
                hand.selectAll()
                hand.copy()
                clipboard.content?.text shouldBe "old\nnew"
                hand.clear()
                hand.selectAll()
                hand.copy()
                clipboard.content?.text shouldBe "new"
            }
        }

        test("shows other parts of its history") {
            withBoard {
                val text = (1..100).joinToString(separator = "\r\n") { number -> "line $number" }
                opened().say(text)
                val pane = checkNotNull(state.current).pane
                pane.refresh()
                val bottom = pane.view.screen.bottom
                hand.scroll(isTop = true)
                pane.view.screen.top shouldBe 0
                hand.page(1)
                pane.view.screen.top shouldBe pane.view.screen.lines.size - 1
                hand.scroll(isTop = false)
                pane.view.screen.top shouldBe bottom
            }
        }

        test("changes in a circle") {
            withBoard {
                hand.turn(1)
                repeat(THREE) { hand.open() }
                state.current?.id shouldBe "t3"
                hand.turn(1)
                state.current?.id shouldBe "t1"
                hand.turn(-1)
                state.current?.id shouldBe "t3"
                hand.focused.first() shouldBe "t3"
                hand.open(side = DockSide.End)
                hand.zoom()
                state.zoomed shouldBe "t4"
            }
        }
    }

    test("the size of the text stays within its bounds and comes back") {
        withBoard {
            hand.enlarge(2)
            store.options.value.fontSize shouldBe USUAL + 2
            hand.enlarge(HUGE)
            store.options.value.fontSize shouldBe LARGEST
            hand.resetSize()
            store.options.value.fontSize shouldBe USUAL
            "$store" shouldBe "OptionsStore(TerminalOptions(profiles=0))"
        }
    }

    test("no question shows its words") {
        val questions = listOf(Question.Close(listOf(SECRET)) {}, Question.Take(SECRET) {})
        questions.joinToString() shouldNotContain SECRET
    }
})
