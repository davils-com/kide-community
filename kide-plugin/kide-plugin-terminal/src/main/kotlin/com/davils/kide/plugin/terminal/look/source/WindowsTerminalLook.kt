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
import com.davils.kide.plugin.terminal.look.LookFiles
import com.davils.kide.plugin.terminal.look.LookSource

internal class WindowsTerminalLook(private val files: LookFiles) : LookSource {
    override suspend fun find(isDark: Boolean): LookColors? {
        val folder = files.variable("LOCALAPPDATA")
        val file = folder?.let { place -> files.first(placesIn(place)) } ?: return null
        val name = nameIn(file.text, isDark)
        val schemes = OBJECT.findAll(file.text).map { found -> valuesOf(found.value) }
        val own = schemes.firstOrNull { values -> values["name"] == name && "background" in values }
        return own?.let(::read)
    }

    private fun placesIn(folder: String): List<String> {
        val packaged = PACKAGES.map { name -> "$folder/Packages/$name/LocalState/settings.json" }
        return packaged + "$folder/Microsoft/Windows Terminal/settings.json"
    }

    private fun nameIn(text: String, isDark: Boolean): String? {
        val rest = text.substringAfter(delimiter = "\"defaults\"", missingDelimiterValue = text)
        val found = CHOICE.find(rest) ?: CHOICE.find(text) ?: return null
        val [_, single, both] = found.groupValues
        val kind = "dark".takeIf { isDark } ?: "light"
        return valuesOf(both)[kind] ?: single.ifEmpty { null }
    }

    private fun valuesOf(text: String): Map<String, String> =
        VALUE.findAll(text).associate { found -> found.groupValues[1] to found.groupValues[2] }

    private fun read(values: Map<String, String>): LookColors {
        val colors = values.mapNotNull { [key, value] -> ColorTexts.hex(value)?.let { color -> key to color } }.toMap()
        val ansi = ORDER.mapIndexedNotNull { index, name -> colors[name]?.let { color -> index to color } }
        return LookColors(
            named = NAMES.filterValues(colors::containsKey).mapValues { [_, name] -> colors.getValue(name) },
            ansi = ansi.toMap(),
        )
    }

    override fun toString(): String = "WindowsTerminalLook"

    private companion object {
        val PACKAGES: List<String> = listOf(
            "Microsoft.WindowsTerminal_8wekyb3d8bbwe",
            "Microsoft.WindowsTerminalPreview_8wekyb3d8bbwe",
        )
        val OBJECT: Regex = Regex("""\{[^{}]*}""")
        val VALUE: Regex = Regex(""""(\w+)"\s*:\s*"([^"]*)"""")
        val CHOICE: Regex = Regex(""""colorScheme"\s*:\s*(?:"([^"]*)"|(\{[^{}]*}))""")
        val ORDER: List<String> = listOf(
            "black", "red", "green", "yellow", "blue", "purple", "cyan", "white",
            "brightBlack", "brightRed", "brightGreen", "brightYellow",
            "brightBlue", "brightPurple", "brightCyan", "brightWhite",
        )
        val NAMES: Map<String, String> = mapOf(
            LookColors.FOREGROUND to "foreground",
            LookColors.BACKGROUND to "background",
            LookColors.CURSOR to "cursorColor",
            LookColors.SELECTION to "selectionBackground",
        )
    }
}
