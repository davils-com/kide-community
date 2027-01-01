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

package com.davils.kide.plugin.terminal.window

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.SystemFont
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontStyle as SystemStyle

private val weights: List<FontWeight> = listOf(FontWeight.Normal, FontWeight.Bold)

private val styles: List<FontStyle> = listOf(FontStyle.Normal, FontStyle.Italic)

@OptIn(ExperimentalTextApi::class)
internal object TerminalFonts {
    fun familyOf(name: String): FontFamily? {
        val found = name.trim().takeIf(::isInstalled) ?: return null
        val fonts = weights.flatMap { weight ->
            styles.map { style -> SystemFont(identity = found, weight = weight, style = style) }
        }
        return FontFamily(fonts)
    }

    private fun isInstalled(name: String): Boolean {
        if (name.isEmpty()) return false
        val isFound = FontMgr.default.matchFamilyStyle(name, SystemStyle.NORMAL)?.use { true }
        return isFound ?: false
    }
}
