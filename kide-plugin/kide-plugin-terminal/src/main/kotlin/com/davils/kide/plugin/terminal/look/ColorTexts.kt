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

private const val HEX: Int = 16

private const val LONG: Int = 6

private const val SHORT: Int = 3

private const val BYTE: Int = 8

private val STARTS: List<String> = listOf("#", "0x")

internal object ColorTexts {
    fun hex(text: String): Int? {
        val plain = text.trim().trim('"', '\'')
        val digits = STARTS.fold(plain) { rest, start -> rest.removePrefix(start) }
        val whole = digits.takeIf { digits.length == LONG } ?: digits.takeIf { it.length == SHORT }?.let(::doubled)
        val isHex = whole?.all { sign -> sign.digitToIntOrNull(HEX) != null } == true
        return whole?.takeIf { isHex }?.toInt(HEX)
    }

    fun decimal(text: String): Int? {
        val parts = text.split(',').map { part -> part.trim().toIntOrNull() ?: -1 }
        val isColor = parts.size >= SHORT && parts.all { part -> part in 0 until HEX * HEX }
        if (!isColor) return null
        val colors = parts.take(SHORT)
        return colors.fold(0) { color, part -> (color shl BYTE) + part }
    }

    private fun doubled(digits: String): String = digits.map { sign -> "$sign$sign" }.joinToString(separator = "")
}
