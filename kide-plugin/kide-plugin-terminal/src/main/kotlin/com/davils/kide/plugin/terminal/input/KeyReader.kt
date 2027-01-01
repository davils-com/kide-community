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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import com.davils.kiro.platform.terminal.input.KeyKind
import com.davils.kiro.platform.terminal.input.KeyModifiers
import com.davils.kiro.platform.terminal.input.KeyPress

private const val FIRST_SIGN: Int = 0x20

private const val DELETE: Int = 0x7F

private const val NO_SIGN: Int = 0xFFFF

private const val EVERY_KEY: Int = 8

internal class KeyReader(private val isMac: Boolean) {
    private val held: MutableSet<Key> = mutableSetOf()
    private var isTold: Boolean = false
    private var half: Char? = null

    fun read(event: KeyEvent, isOptionAlt: Boolean, kittyFlags: Int): KeyReading {
        if (event.type == KeyEventType.KeyDown) return pressed(event, isOptionAlt, kittyFlags and EVERY_KEY != 0)
        val end = event.takeIf { event.type == KeyEventType.KeyUp }
        return end?.let(::released) ?: typed(event)
    }

    fun forget() {
        held.clear()
        half = null
    }

    private fun pressed(event: KeyEvent, isOptionAlt: Boolean, isEveryKey: Boolean): KeyReading {
        val kind = KeyKind.Press.takeIf { held.add(event.key) } ?: KeyKind.Repeat
        isTold = false
        if (isOfSystem(event)) return KeyReading.Foreign
        val isWriting = event.isCtrlPressed && event.isAltPressed && isSign(event.utf16CodePoint)
        val isAlt = isAlt(event, isOptionAlt) && !isWriting
        val isControl = event.isCtrlPressed && !isWriting
        val isHeld = isAlt || isControl
        val name = KeyNames.of(event.key)
        isTold = name != null || isHeld || isEveryKey
        val base = baseOf(event)
        val press = KeyPress(
            key = name,
            text = signOf(event, base, isHeld),
            code = base,
            modifiers = modifiersOf(event, isAlt = isAlt, isControl = isControl),
            kind = kind,
        )
        return KeyReading.Press(press).takeIf { isTold } ?: KeyReading.Waiting
    }

    private fun released(event: KeyEvent): KeyReading {
        val isKnown = held.remove(event.key)
        if (!isKnown || isOfSystem(event)) return KeyReading.Foreign
        val press = KeyPress(
            key = KeyNames.of(event.key),
            code = baseOf(event),
            modifiers = modifiersOf(event, isAlt = event.isAltPressed, isControl = event.isCtrlPressed),
            kind = KeyKind.Release,
        )
        return KeyReading.Press(press)
    }

    private fun typed(event: KeyEvent): KeyReading {
        val code = event.utf16CodePoint
        val isOpen = !isTold && !isOfSystem(event) && isSign(code)
        val first = half
        if (isOpen) half = code.toChar().takeIf(Char::isHighSurrogate)
        if (!isOpen || half != null) return KeyReading.Waiting
        return KeyReading.Text("${first?.toString().orEmpty()}${code.toChar()}")
    }

    private fun isOfSystem(event: KeyEvent): Boolean = isMac && event.isMetaPressed

    private fun isAlt(event: KeyEvent, isOptionAlt: Boolean): Boolean = event.isAltPressed && (isOptionAlt || !isMac)

    private fun signOf(event: KeyEvent, base: Int, isHeld: Boolean): String {
        val code = event.utf16CodePoint
        val isPlain = isSign(code) && !(isMac && isHeld)
        val sign = code.takeIf { isPlain } ?: base
        val char = sign.takeIf(::isSign)?.toChar()
        val text = char?.toString().orEmpty()
        val isUpper = event.isShiftPressed && !isPlain
        return text.uppercase().takeIf { isUpper } ?: text
    }

    private fun baseOf(event: KeyEvent): Int {
        val code = event.key.nativeKeyCode
        val letter = code.takeIf { it in LETTERS }?.let { found -> found + FIRST_SIGN }
        val sign = code.takeIf { it in SIGNS }
        val typed = event.utf16CodePoint.takeIf(::isSign) ?: 0
        return letter ?: sign ?: typed.toChar().lowercaseChar().code
    }

    private fun modifiersOf(event: KeyEvent, isAlt: Boolean, isControl: Boolean): KeyModifiers = KeyModifiers(
        isShift = event.isShiftPressed,
        isAlt = isAlt,
        isControl = isControl,
        isSuper = event.isMetaPressed,
    )

    private fun isSign(code: Int): Boolean = code >= FIRST_SIGN && code != DELETE && code != NO_SIGN

    private companion object {
        val LETTERS: IntRange = 'A'.code..'Z'.code
        val SIGNS: Set<Int> = "0123456789,-./;=[\\] ".map { sign -> sign.code }.toSet()
    }
}
