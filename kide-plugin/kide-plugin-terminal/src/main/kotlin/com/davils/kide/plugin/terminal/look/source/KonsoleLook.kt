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

private const val COLORS: Int = 8

internal class KonsoleLook(private val files: LookFiles) : LookSource {
    override suspend fun find(isDark: Boolean): LookColors? {
        val own = listOf("${files.config}/konsolerc")
        val profile = valueOf(places = own, section = "Desktop Entry", key = "DefaultProfile")
        val scheme = profile?.let { name ->
            valueOf(places = places(name), section = "Appearance", key = "ColorScheme")
        }
        return scheme?.let { name -> files.first(places("$name.colorscheme")) }?.let(::read)
    }

    private fun places(name: String): List<String> =
        listOf(files.data, "/usr/local/share", "/usr/share").map { folder -> "$folder/konsole/$name" }

    private suspend fun valueOf(places: List<String>, section: String, key: String): String? {
        val sections = files.first(places)?.sections() ?: return null
        return sections[section]?.get(key)
    }

    private fun read(file: LookFile): LookColors {
        val sections = file.sections()
        val found = sections.mapValues { [_, values] -> values["Color"]?.let(ColorTexts::decimal) }
        val colors = found.mapNotNull { [name, color] -> color?.let { name to color } }.toMap()
        val ansi = (0 until COLORS).flatMap { index ->
            listOf(index to colors["Color$index"], index + COLORS to colors["Color${index}Intense"])
        }
        return LookColors(
            named = NAMES.filterValues(colors::containsKey).mapValues { [_, name] -> colors.getValue(name) },
            ansi = ansi.mapNotNull { [index, color] -> color?.let { found -> index to found } }.toMap(),
        )
    }

    private companion object {
        val NAMES: Map<String, String> = mapOf(
            LookColors.FOREGROUND to "Foreground",
            LookColors.BACKGROUND to "Background",
        )
    }
}
