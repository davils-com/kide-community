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

package com.davils.kide.plugin.terminal.window

import androidx.compose.ui.input.key.Key
import com.davils.kide.plugin.terminal.fixture.ScreenBench
import com.davils.kide.plugin.terminal.fixture.withScreen
import com.davils.kide.plugin.terminal.mode.LinkMode
import com.davils.kide.plugin.terminal.mode.MarkMode
import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kide.plugin.terminal.pane.TerminalPane
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith

private const val TARGET: String = "https://a.example"

private const val LIST: String = "git log"

private const val SAVE: String = "Save as text"

private const val BEGIN: String = "Start recording"

private const val MENU: String = "Arrangements"

private const val ALPHA: String = "alpha"

private const val FIRST: String = "1 of 2"

private const val FOUND: String = "2 of 2"

private const val SNIPPETS: String = "snippets: [{ name: Log, text: $LIST, isRun: true }]"

private const val NAME: String = "build"

private const val LOCK: String = "Read only"

private const val WORD: String = "hello"

private const val PAIR: String = "pair"

private const val ONLY: String = "1 of 1"

private const val FOUR: Int = 4

private const val PAGE: String = "terminal.html"

private const val RECORD: String = "terminal.cast"

private val ScreenBench.pane: TerminalPane get() = checkNotNull(board.state.value.current).pane

private val ScreenBench.saved: Map<String, String>
    get() = picker.saved.mapValues { [_, content] -> content.decodeToString() }

private val WITH_BOTH: List<Key> = listOf(Key.CtrlLeft, Key.ShiftLeft)

private fun ScreenBench.awaitLayouts(count: Int) {
    await {
        val state = board.state.value
        state.layouts.size == count
    }
}

private fun ScreenBench.choose(vararg entries: String) {
    openMenu()
    entries.forEach(::click)
}

class ToolScreenTest : FunSpec({
    context("the search") {
        test("finds the places, goes through them and ends") {
            withScreen {
                process.say("alpha\r\nbeta\r\nalpha")
                awaitText("beta")
                choose("Find")
                enter(ALPHA)
                awaitText(FOUND)
                strike(listOf(Key.Enter))
                awaitText(FIRST)
                strike(listOf(Key.ShiftLeft, Key.Enter))
                awaitText(FOUND)
                clickIcon("Find older")
                awaitText(FIRST)
                clickIcon("Find newer")
                awaitText(FOUND)
                enter("beta")
                awaitText(ONLY)
                strike(listOf(Key.Escape))
                awaitNoText(ONLY)
                process.typed shouldBe ""
            }
        }

        test("says when nothing is found and when the expression has an error") {
            withScreen {
                process.say("Alpha alphabet")
                awaitText("alphabet")
                clickTerminal()
                press(mac = listOf(Key.MetaLeft, Key.F), other = listOf(Key.CtrlLeft, Key.ShiftLeft, Key.F))
                enter(ALPHA)
                awaitText(FOUND)
                clickIcon("Match case")
                awaitText(ONLY)
                clickIcon("Whole words")
                awaitText("Nothing found")
                clickIcon("Regular expression")
                enter("(")
                awaitText("Invalid expression")
                clickIcon("Close the search")
                awaitNoText("Invalid expression")
            }
        }
    }

    context("the keyboard") {
        test("selects and chooses links without the shell") {
            withScreen {
                process.say("see $TARGET")
                awaitText(TARGET)
                choose("Select with the keyboard")
                await { pane.mode is MarkMode }
                awaitText("Arrows move")
                press(listOf(Key.MoveHome))
                press(listOf(Key.Enter))
                await { clipboard.content?.text == "see $TARGET" }
                choose("Choose a link with the keyboard")
                await { pane.mode is LinkMode }
                awaitText("Arrows choose")
                press(listOf(Key.Enter))
                await { links.targets == listOf(TARGET) }
                process.typed shouldBe ""
            }
        }
    }

    context("the shortcuts of the tools") {
        test("reach the terminal") {
            withScreen {
                process.say("alpha alpha\r\n$TARGET")
                awaitText(TARGET)
                clickTerminal()
                chord(Key.B)
                await { pane.bookmarks.lines.size == 1 }
                press(mac = listOf(Key.MetaLeft, Key.ShiftLeft, Key.DirectionUp), other = WITH_BOTH + Key.PageUp)
                press(mac = listOf(Key.MetaLeft, Key.ShiftLeft, Key.DirectionDown), other = WITH_BOTH + Key.PageDown)
                chord(Key.M, hasShift = true)
                await { pane.mode is MarkMode }
                chord(Key.L, hasShift = true)
                await { pane.mode is LinkMode }
                press(listOf(Key.Escape))
                await { pane.mode == null }
                chord(Key.F)
                enter(ALPHA)
                awaitText(FOUND)
                clickTerminal()
                press(mac = listOf(Key.MetaLeft, Key.G), other = listOf(Key.AltLeft, Key.F3))
                awaitText(FIRST)
                press(
                    mac = listOf(Key.MetaLeft, Key.ShiftLeft, Key.G),
                    other = listOf(Key.AltLeft, Key.ShiftLeft, Key.F3),
                )
                awaitText(FOUND)
                process.typed shouldBe ""
            }
        }

        test("close the tool window") {
            withScreen {
                clickTerminal()
                press(listOf(Key.AltLeft, Key.F12))
                val workspace = checkNotNull(window.workspace)
                await {
                    val current = workspace.state.value
                    current.layout.shown.isEmpty()
                }
            }
        }
    }

    context("a tab") {
        test("shows the progress of its program") {
            withScreen {
                mapOf("1;42" to "42 %", "2;42" to "!", "3" to "…").forEach { [progress, sign] ->
                    process.say("\u001B]9;4;$progress\u0007")
                    awaitText(sign)
                }
            }
        }
    }

    context("a hash") {
        test("is copied") {
            withScreen {
                pane.wish(PaneWish.Open("466fb7f9"))
                await { clipboard.content?.text == "466fb7f9" }
                pane.wish(PaneWish.Open("./gone.txt"))
                links.targets shouldBe emptyList()
            }
        }
    }

    context("the menu") {
        test("sets a bookmark, locks the terminal and shares what is typed") {
            withScreen {
                choose("Bookmark the line")
                await { pane.bookmarks.lines.size == 1 }
                choose(LOCK)
                await { pane.isLocked }
                choose(LOCK)
                await { !pane.isLocked }
                choose("Type in all shown terminals")
                await { board.state.value.isShared }
                awaitText("Typing goes to all shown terminals")
            }
        }

        test("gives the terminal another name") {
            withScreen {
                choose("Rename")
                awaitText("Rename the terminal")
                enter(NAME)
                strike(listOf(Key.Enter))
                awaitText(NAME)
                awaitNoText("Rename the terminal")
                choose("Rename")
                click("Cancel")
                val current = checkNotNull(board.state.value.current)
                current.name shouldBe NAME
            }
        }

        test("keeps an arrangement, opens it again and removes it") {
            withScreen {
                choose("Split right")
                awaitProcesses(2)
                choose(MENU, "Save this arrangement…")
                awaitText("Save the arrangement")
                enter(PAIR)
                click("Save")
                awaitLayouts(1)
                choose(MENU, PAIR)
                awaitProcesses(FOUR)
                choose(MENU, "Remove", PAIR)
                awaitLayouts(0)
            }
        }

        test("types a snippet") {
            withScreen(SNIPPETS) {
                choose("Snippets", "Log")
                await { process.typed == "$LIST\r" }
            }
        }

        test("saves the text, the page and a recording") {
            withScreen {
                process.say(WORD)
                awaitText(WORD)
                choose(SAVE)
                await { saved["terminal.txt"]?.trim() == WORD }
                choose("Save as HTML")
                await { PAGE in saved }
                saved[PAGE].orEmpty() shouldStartWith "<!DOCTYPE html>"
                choose(BEGIN)
                awaitText("Recording")
                process.say("again")
                choose("Stop recording and save")
                await { RECORD in saved }
                saved[RECORD].orEmpty() shouldContain "again"
            }
        }

        test("keeps what the administrator does not allow closed") {
            withScreen("isSavable: false\nisRecordable: false") {
                choose(SAVE, BEGIN)
                pane.session.recorder.isRunning shouldBe false
                saved shouldBe emptyMap()
            }
        }
    }

    context("closing the window") {
        test("asks while a program runs, and only then") {
            withScreen {
                process.running = "vim"
                leaving {
                    await { window.pages.confirmation.pending.value != null }
                    window.pages.confirmation.cancel()
                }
                window.pages.confirmation.pending.value shouldBe null
                process.running = null
                leaving { window.pages.confirmation.pending.value shouldBe null }
            }
        }
    }
})
