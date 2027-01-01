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

package com.davils.kide.plugin.terminal.look

import com.davils.kiro.platform.terminal.color.TerminalPalette

private const val RED: Double = 0.299

private const val GREEN: Double = 0.587

private const val BLUE: Double = 0.114

private const val MIDDLE: Double = 128.0

private const val BYTE: Int = 8

private const val MASK: Int = 0xFF

internal class LookColors(val named: Map<String, Int> = emptyMap(), val ansi: Map<Int, Int> = emptyMap()) {
    private val isEmpty: Boolean get() = named.isEmpty() && ansi.isEmpty()

    fun over(below: LookColors): LookColors = LookColors(named = below.named + named, ansi = below.ansi + ansi)

    fun toPalette(usual: TerminalPalette): TerminalPalette? {
        if (isEmpty) return null
        val background = named[BACKGROUND] ?: usual.background
        val foreground = named[FOREGROUND] ?: usual.foreground
        return TerminalPalette(
            foreground = foreground,
            background = background,
            cursor = named[CURSOR] ?: foreground,
            selection = named[SELECTION] ?: usual.selection,
            selectionText = named[SELECTION_TEXT] ?: usual.selectionText,
            ansi = usual.ansi.mapIndexed { index, color -> ansi[index] ?: color },
            isDark = lightOf(background) < MIDDLE,
        )
    }

    companion object {
        const val BACKGROUND: String = "background"
        const val FOREGROUND: String = "foreground"
        const val CURSOR: String = "cursor"
        const val SELECTION: String = "selection"
        const val SELECTION_TEXT: String = "selection-text"

        private fun lightOf(color: Int): Double {
            val red = color shr BYTE * 2 and MASK
            val green = color shr BYTE and MASK
            val blue = color and MASK
            return red * RED + green * GREEN + blue * BLUE
        }
    }
}
