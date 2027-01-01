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

import com.davils.kide.plugin.terminal.fixture.FakeFiles
import com.davils.kide.plugin.terminal.fixture.HOME
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

private const val CONFIG: String = "$HOME/.config"

private const val LIGHT: Int = 0xEFF1F5

private const val DARK: Int = 0x1E1E2E

private const val RED: Int = 0xF38BA8

private const val WHITE: Int = 0xFFFFFF

private const val BRIGHT: Int = 9

private val USUAL: TerminalPalette = TerminalPalette.Dark

private fun text(vararg lines: String): String = lines.joinToString(separator = "\n")

private fun settingsOf(choice: String, scheme: String): String =
    """{"profiles": {"defaults": {"colorScheme": $choice}}, "schemes": [$scheme]}"""

private fun looksOf(vararg texts: Pair<String, String>, variables: Map<String, String> = emptyMap()): Looks {
    val facts = HostFacts(system = TerminalSystem.Linux, environment = variables, home = HOME, language = "en_US")
    return Looks(LookFiles(facts = facts, files = FakeFiles(texts = texts.toMap())))
}

class LooksTest : FunSpec({
    context("the colors of another terminal") {
        test("are those of Kide without a choice and without its files") {
            looksOf().paletteOf(LookChoice.Kide, USUAL) shouldBeSameInstanceAs USUAL
            LookChoice.entries.forEach { choice -> looksOf().paletteOf(choice, USUAL) shouldBeSameInstanceAs USUAL }
            val empty = looksOf("$CONFIG/kitty/kitty.conf" to "font_size 12")
            empty.paletteOf(LookChoice.Kitty, USUAL) shouldBeSameInstanceAs USUAL
        }

        test("come from Kitty with the files it includes") {
            val looks = looksOf(
                "$CONFIG/kitty/kitty.conf" to text("# mine", "color1 #000000", "include theme.conf", "cursor #fff"),
                "$CONFIG/kitty/theme.conf" to text("background   #1e1e2e", "color1 #f38ba8", "include kitty.conf"),
            )
            val palette = looks.paletteOf(LookChoice.Kitty, USUAL)
            palette.background shouldBe DARK
            palette.ansi[1] shouldBe RED
            palette.cursor shouldBe WHITE
            palette.foreground shouldBe USUAL.foreground
        }

        test("come from Ghostty for the dark and the light look") {
            val looks = looksOf(
                "$CONFIG/ghostty/config" to text("theme = light:Day,dark:Night", "config-file = ?more"),
                "$CONFIG/ghostty/more" to "palette = 9=#f38ba8",
                "$CONFIG/ghostty/themes/Night" to text("background = #1e1e2e", "palette = 1=#f38ba8"),
                "$CONFIG/ghostty/themes/Day" to text("background = #eff1f5", "palette = x=#f38ba8", "foreground = red"),
            )
            val dark = looks.paletteOf(LookChoice.Ghostty, USUAL)
            listOf(dark.background, dark.ansi[1], dark.ansi[BRIGHT]) shouldBe listOf(DARK, RED, RED)
            dark.isDark shouldBe true
            val light = looks.paletteOf(LookChoice.Ghostty, lightOf(USUAL))
            light.background shouldBe LIGHT
            light.isDark shouldBe false
        }

        test("come from Alacritty, its own before those it imports") {
            val looks = looksOf(
                "$CONFIG/alacritty/alacritty.toml" to text(
                    "[general]",
                    "import = [\"~/themes/night.toml\", 'gone.toml']",
                    "[colors.bright]",
                    "red = \"0xf38ba8\"",
                ),
                "$HOME/themes/night.toml" to text(
                    "[colors.primary]",
                    "background = '#1e1e2e'",
                    "[colors.bright]",
                    "red = '#000000'",
                ),
            )
            val palette = looks.paletteOf(LookChoice.Alacritty, USUAL)
            palette.background shouldBe DARK
            palette.ansi[BRIGHT] shouldBe RED
        }

        test("come from the scheme of Konsole's profile") {
            val data = "$HOME/.local/share/konsole"
            val looks = looksOf(
                "$CONFIG/konsolerc" to text("[Desktop Entry]", "DefaultProfile=Mine.profile"),
                "$data/Mine.profile" to text("[Appearance]", "ColorScheme=Night"),
                "$data/Night.colorscheme" to text(
                    "[Background]",
                    "Color=30,30,46",
                    "[Color1Intense]",
                    "Color=243,139,168",
                    "[Color2]",
                    "Color=300,0,0",
                ),
            )
            val palette = looks.paletteOf(LookChoice.Konsole, USUAL)
            palette.background shouldBe DARK
            palette.ansi[BRIGHT] shouldBe RED
            palette.ansi[2] shouldBe USUAL.ansi[2]
        }

        test("come from the scheme Windows Terminal uses by default") {
            val place = "/local/Microsoft/Windows Terminal/settings.json"
            val scheme = """{"name": "Night", "background": "#1E1E2E", "brightRed": "#F38BA8"}"""
            val single = settingsOf(choice = """"Night"""", scheme = scheme)
            val both = settingsOf(choice = """{"dark": "Night", "light": "Day"}""", scheme = scheme)
            listOf(single, both).forEach { settings ->
                val looks = looksOf(place to settings, variables = mapOf("LOCALAPPDATA" to "/local"))
                val palette = looks.paletteOf(LookChoice.WindowsTerminal, USUAL)
                palette.background shouldBe DARK
                palette.ansi[BRIGHT] shouldBe RED
            }
        }
    }
})

private fun lightOf(palette: TerminalPalette): TerminalPalette = TerminalPalette(
    foreground = palette.foreground,
    background = palette.background,
    cursor = palette.cursor,
    selection = palette.selection,
    selectionText = palette.selectionText,
    ansi = palette.ansi,
    isDark = false,
)
