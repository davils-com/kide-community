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

package com.davils.kide.engine.core.data.dto.theme

import androidx.compose.ui.graphics.Color
import com.davils.kiro.application.core.data.DataTransferObject
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.color.toHex
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private fun <K : Any> colorsOf(texts: Map<String, String>, find: (String) -> K?): Map<K, Color> {
    val known = texts.mapNotNull { [key, text] -> find(key)?.to(hexColor(text)) }
    val colors = known.mapNotNull { [key, color] -> color?.let { shown -> key to shown } }
    return colors.toMap()
}

private fun <K : Any> textsOf(colors: Map<K, Color>, name: (K) -> String): Map<String, String> =
    colors.entries.associate { [key, color] -> name(key) to color.toHex() }

@Serializable
@SerialName("com.davils.kiro.application.addon.navigation.config.ThemeSettings")
internal data class ThemeFileRecord(
    val name: String = "",
    val mode: Mode = Mode.Dark,
    val colors: Map<String, String> = emptyMap(),
    val roles: Map<String, String> = emptyMap(),
    val terminal: Map<String, String> = emptyMap(),
) : DataTransferObject {
    fun toScheme(fallback: String): ColorScheme {
        val shown = name.ifBlank { fallback }
        return ColorScheme(
            name = shown.take(ColorScheme.MAX_NAME_LENGTH),
            isDark = mode == Mode.Dark,
            base = colorsOf(colors, BaseColor::of),
            roles = colorsOf(roles, ColorRole::of),
            terminal = colorsOf(terminal, TerminalColor::of),
        )
    }

    @Serializable
    enum class Mode {
        @SerialName("light")
        Light,

        @SerialName("dark")
        Dark,
    }

    companion object {
        fun of(scheme: ColorScheme): ThemeFileRecord = ThemeFileRecord(
            name = scheme.name,
            mode = Mode.Dark.takeIf { scheme.isDark } ?: Mode.Light,
            colors = textsOf(scheme.base, BaseColor::key),
            roles = textsOf(scheme.roles, ColorRole::path),
            terminal = textsOf(scheme.terminal, TerminalColor::key),
        )
    }
}
