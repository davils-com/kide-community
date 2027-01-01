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

internal class GhosttyLook(private val files: LookFiles) : LookSource {
    override suspend fun find(isDark: Boolean): LookColors? {
        val own = listOf("${files.config}/ghostty", "${files.home}/Library/Application Support/com.mitchellh.ghostty")
        val read = own.flatMap { folder -> FILES.map { name -> "$folder/$name" } }
        val found = read.mapNotNull { place -> files.first(listOf(place)) }
        if (found.isEmpty()) return null
        val pairs = found.flatMap { file -> file.pairs('=') + included(file) }
        val theme = pairs.lastOrNull { [key, _] -> key == "theme" }?.second
        val below = theme?.let { name -> themed(nameOf(name, isDark)) } ?: LookColors()
        return colorsOf(pairs).over(below)
    }

    private suspend fun included(file: LookFile): List<Pair<String, String>> {
        val names = file.pairs('=').filter { [key, _] -> key == "config-file" }
        val places = names.map { [_, name] -> files.beside(file, name.trim('"').removePrefix("?")) }
        val found = places.mapNotNull { place -> files.first(listOf(place)) }
        return found.flatMap { other -> other.pairs('=') }
    }

    private suspend fun themed(name: String): LookColors? {
        val own = "${files.config}/ghostty/themes"
        val places = (listOf(own) + THEMES).map { folder -> "$folder/$name" }
        val whole = listOf(name).filter { it.startsWith('/') }
        return files.first(whole + places)?.let { file -> colorsOf(file.pairs('=')) }
    }

    private fun nameOf(theme: String, isDark: Boolean): String {
        val kind = "dark:".takeIf { isDark } ?: "light:"
        val name = theme.trim('"')
        val wanted = name.split(',').firstOrNull { part -> part.trim().startsWith(kind) } ?: name
        return wanted.trim().removePrefix(kind)
    }

    private fun colorsOf(pairs: List<Pair<String, String>>): LookColors {
        val named = pairs.mapNotNull { [key, value] -> named(NAMES[key], value) }
        val ansi = pairs.filter { [key, _] -> key == "palette" }.mapNotNull { [_, value] -> numbered(value) }
        return LookColors(named = named.toMap(), ansi = ansi.toMap())
    }

    private fun named(name: String?, value: String): Pair<String, Int>? {
        val color = ColorTexts.hex(value) ?: return null
        return name?.let { found -> found to color }
    }

    private fun numbered(value: String): Pair<Int, Int>? {
        val index = value.takeWhile(Char::isDigit).toIntOrNull() ?: return null
        return ColorTexts.hex(value.substringAfter('='))?.let { color -> index to color }
    }

    private companion object {
        val FILES: List<String> = listOf("config", "config.ghostty")
        val THEMES: List<String> = listOf(
            "/Applications/Ghostty.app/Contents/Resources/ghostty/themes",
            "/usr/local/share/ghostty/themes",
            "/usr/share/ghostty/themes",
        )
        val NAMES: Map<String, String> = mapOf(
            "foreground" to LookColors.FOREGROUND,
            "background" to LookColors.BACKGROUND,
            "cursor-color" to LookColors.CURSOR,
            "selection-background" to LookColors.SELECTION,
            "selection-foreground" to LookColors.SELECTION_TEXT,
        )
    }
}
