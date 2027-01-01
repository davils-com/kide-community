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
import com.davils.kiro.platform.terminal.color.TerminalColors

internal class ScreenColors(val terminal: TerminalColors, isReversed: Boolean) {
    private val back: Color = colorOf(terminal.background)
    private val front: Color = colorOf(terminal.foreground)

    val background: Color = front.takeIf { isReversed } ?: back
    val foreground: Color = back.takeIf { isReversed } ?: front
    val cursor: Color = colorOf(terminal.cursor)

    override fun equals(other: Any?): Boolean = other is ScreenColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ScreenColors($terminal)"

    private fun values(): List<Color> = listOf(background, foreground, cursor)
}
