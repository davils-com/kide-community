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

private const val BRIGHT: Int = 8

internal class AlacrittyLook(private val files: LookFiles) : LookSource {
    override suspend fun find(isDark: Boolean): LookColors? {
        val windows = files.variable("APPDATA")?.let { folder -> "$folder/alacritty/alacritty.toml" }
        val places = listOfNotNull(
            windows,
            "${files.config}/alacritty/alacritty.toml",
            "${files.config}/alacritty.toml",
            "${files.home}/.alacritty.toml",
        )
        return files.first(places)?.let { file -> read(file, 0) }
    }

    private suspend fun read(file: LookFile, depth: Int): LookColors {
        val sections = file.sections()
        val named = NAMES.mapNotNull { [name, place] -> colorAt(sections, place)?.let { color -> name to color } }
        val usual = ansiOf(sections["colors.normal"], 0)
        val own = LookColors(named = named.toMap(), ansi = usual + ansiOf(sections["colors.bright"], BRIGHT))
        val below = importsOf(file).filter { depth < DEEPEST }
        return below.reversed().fold(own) { colors, found -> colors.over(read(found, depth + 1)) }
    }

    private suspend fun importsOf(file: LookFile): List<LookFile> {
        val imports = IMPORT.find(file.text) ?: return emptyList()
        val names = NAME.findAll(imports.value).map { found -> files.beside(file, found.groupValues.last()) }
        val places = names.toList()
        return places.mapNotNull { place -> files.first(listOf(place)) }
    }

    private fun colorAt(sections: Map<String, Map<String, String>>, place: Pair<String, String>): Int? {
        val [section, key] = place
        return sections[section]?.get(key)?.let(ColorTexts::hex)
    }

    private fun ansiOf(section: Map<String, String>?, first: Int): Map<Int, Int> {
        val colors = ORDER.mapIndexed { index, name -> index + first to section?.get(name)?.let(ColorTexts::hex) }
        return colors.mapNotNull { [index, color] -> color?.let { found -> index to found } }.toMap()
    }

    private companion object {
        val IMPORT: Regex = Regex("""(?m)^\s*import\s*=\s*\[([^]]*)]""")
        val NAME: Regex = Regex("""["']([^"']+)["']""")
        val ORDER: List<String> = listOf("black", "red", "green", "yellow", "blue", "magenta", "cyan", "white")
        val NAMES: Map<String, Pair<String, String>> = mapOf(
            LookColors.FOREGROUND to Pair(first = "colors.primary", second = "foreground"),
            LookColors.BACKGROUND to Pair(first = "colors.primary", second = "background"),
            LookColors.CURSOR to Pair(first = "colors.cursor", second = "cursor"),
            LookColors.SELECTION to Pair(first = "colors.selection", second = "background"),
            LookColors.SELECTION_TEXT to Pair(first = "colors.selection", second = "text"),
        )
    }
}
