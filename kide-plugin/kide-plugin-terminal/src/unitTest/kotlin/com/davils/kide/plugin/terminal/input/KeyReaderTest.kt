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

package com.davils.kide.plugin.terminal.input

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import com.davils.kiro.platform.terminal.input.KeyKind
import com.davils.kiro.platform.terminal.input.KeyModifiers
import com.davils.kiro.platform.terminal.input.KeyPress
import com.davils.kiro.platform.terminal.input.TerminalKey
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val EVERY_KEY: Int = 8

private const val SMILE: String = "\uD83D\uDE00"

private const val SHIFT: String = "shift"

private val CONTROL: KeyModifiers = KeyModifiers(isControl = true)

@OptIn(InternalComposeUiApi::class)
private fun typed(sign: Char): KeyEvent =
    KeyEvent(key = Key.Unknown, type = KeyEventType.Unknown, codePoint = sign.code)

@OptIn(InternalComposeUiApi::class)
private fun event(
    key: Key,
    type: KeyEventType = KeyEventType.KeyDown,
    code: Int = 0,
    held: Set<String> = emptySet(),
): KeyEvent = KeyEvent(
    key = key,
    type = type,
    codePoint = code,
    isCtrlPressed = "ctrl" in held,
    isAltPressed = "alt" in held,
    isShiftPressed = SHIFT in held,
    isMetaPressed = "meta" in held,
)

private fun KeyReader.take(event: KeyEvent, isOptionAlt: Boolean = false, flags: Int = 0): KeyReading =
    read(event = event, isOptionAlt = isOptionAlt, kittyFlags = flags)

private fun KeyReader.press(event: KeyEvent, isOptionAlt: Boolean = false, flags: Int = 0): KeyPress =
    take(event, isOptionAlt, flags).shouldBeInstanceOf<KeyReading.Press>().press

private fun KeyReader.text(event: KeyEvent): String = take(event).shouldBeInstanceOf<KeyReading.Text>().text

class KeyReaderTest : FunSpec({
    context("a key with a name") {
        test("is told when it goes down, again and up") {
            val reader = KeyReader(isMac = false)
            reader.press(event(Key.DirectionUp)).key shouldBe TerminalKey.Up
            reader.press(event(Key.DirectionUp)).kind shouldBe KeyKind.Repeat
            reader.press(event(Key.DirectionUp, KeyEventType.KeyUp)).kind shouldBe KeyKind.Release
            reader.take(event(Key.DirectionUp, KeyEventType.KeyUp)) shouldBe KeyReading.Foreign
        }

        test("is a new press after the terminal lost the focus") {
            val reader = KeyReader(isMac = false)
            val _ = reader.press(event(Key.F1))
            reader.forget()
            reader.press(event(Key.F1)).kind shouldBe KeyKind.Press
        }
    }

    context("a sign") {
        test("waits for the text it writes") {
            val reader = KeyReader(isMac = false)
            reader.take(event(Key.A, code = 'a'.code)) shouldBe KeyReading.Waiting
            reader.text(typed('a')) shouldBe "a"
        }

        test("of two halves is written once") {
            val reader = KeyReader(isMac = false)
            reader.take(typed(SMILE.first())) shouldBe KeyReading.Waiting
            reader.text(typed(SMILE.last())) shouldBe SMILE
            reader.text(typed('a')) shouldBe "a"
        }

        test("that cannot be seen is no text") {
            val reader = KeyReader(isMac = false)
            val readings = listOf('\u0003', '\u007F', '\uFFFF').map { sign -> reader.take(typed(sign)) }
            readings.distinct() shouldBe listOf(KeyReading.Waiting)
        }

        test("is a key as well when the program wants to hear every key") {
            val reader = KeyReader(isMac = false)
            val press = reader.press(event(Key.A, code = 'A'.code, held = setOf(SHIFT)), flags = EVERY_KEY)
            press.text shouldBe "A"
            press.code shouldBe 'a'.code
            reader.take(typed('A')) shouldBe KeyReading.Waiting
        }
    }

    context("a sign with Control or Alt") {
        test("is a key, and the text after it is not written again") {
            val reader = KeyReader(isMac = false)
            val press = reader.press(event(Key.C, code = 3, held = setOf("ctrl")))
            press.modifiers shouldBe CONTROL
            press.code shouldBe 'c'.code
            press.text shouldBe "c"
            reader.take(typed('c')) shouldBe KeyReading.Waiting
        }

        test("keeps its large form") {
            val reader = KeyReader(isMac = false)
            reader.press(event(Key.C, code = 3, held = setOf("ctrl", SHIFT))).text shouldBe "C"
        }

        test("with both is what the keyboard writes with them") {
            val reader = KeyReader(isMac = false)
            reader.take(event(Key.Q, code = '@'.code, held = setOf("ctrl", "alt"))) shouldBe KeyReading.Waiting
            reader.text(typed('@')) shouldBe "@"
        }

        test("has no code when nothing is known of it") {
            val reader = KeyReader(isMac = false)
            reader.press(event(Key.VolumeUp, held = setOf("ctrl"))).code shouldBe 0
            reader.press(event(Key.VolumeDown, code = 'Ö'.code, held = setOf("alt"))).code shouldBe 'ö'.code
        }
    }

    context("on a Mac") {
        test("Option writes signs until it is Alt") {
            val reader = KeyReader(isMac = true)
            reader.take(event(Key.L, code = '@'.code, held = setOf("alt"))) shouldBe KeyReading.Waiting
            reader.text(typed('@')) shouldBe "@"
            val press = reader.press(event(Key.B, code = '∫'.code, held = setOf("alt")), isOptionAlt = true)
            press.text shouldBe "b"
            press.modifiers.isAlt shouldBe true
        }

        test("keys with Command belong to Kide") {
            val reader = KeyReader(isMac = true)
            listOf(KeyEventType.KeyDown, KeyEventType.KeyUp).forEach { type ->
                reader.take(event(Key.C, type = type, held = setOf("meta"))) shouldBe KeyReading.Foreign
            }
        }
    }
})
