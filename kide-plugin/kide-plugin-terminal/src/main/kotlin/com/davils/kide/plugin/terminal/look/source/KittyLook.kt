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

package com.davils.kide.plugin.terminal.look.source

import com.davils.kide.plugin.terminal.look.ColorTexts
import com.davils.kide.plugin.terminal.look.LookColors
import com.davils.kide.plugin.terminal.look.LookFile
import com.davils.kide.plugin.terminal.look.LookFiles
import com.davils.kide.plugin.terminal.look.LookSource

private const val DEEPEST: Int = 5

internal class KittyLook(private val files: LookFiles) : LookSource {
    override suspend fun find(isDark: Boolean): LookColors? {
        val folder = files.variable("KITTY_CONFIG_DIRECTORY") ?: "${files.config}/kitty"
        val file = files.first(listOf("$folder/kitty.conf")) ?: return null
        return read(file, 0)
    }

    private suspend fun read(file: LookFile, depth: Int): LookColors =
        file.pairs(' ').fold(LookColors()) { colors, [key, value] ->
            val isIncluded = key == "include" && depth < DEEPEST
            val included = files.first(listOf(files.beside(file, value)).filter { isIncluded })
            val next = included?.let { found -> read(found, depth + 1) } ?: one(key, value)
            next.over(colors)
        }

    private fun one(key: String, value: String): LookColors {
        val color = ColorTexts.hex(value) ?: return LookColors()
        val index = key.removePrefix("color").toIntOrNull()
        val name = NAMES[key]
        return LookColors(
            named = listOfNotNull(name).associateWith { color },
            ansi = listOfNotNull(index).associateWith { color },
        )
    }

    private companion object {
        val NAMES: Map<String, String> = mapOf(
            "foreground" to LookColors.FOREGROUND,
            "background" to LookColors.BACKGROUND,
            "cursor" to LookColors.CURSOR,
            "selection_background" to LookColors.SELECTION,
            "selection_foreground" to LookColors.SELECTION_TEXT,
        )
    }
}
