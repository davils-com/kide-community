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

package com.davils.kide.engine.core.data.service.appearance

import androidx.compose.ui.graphics.Color
import com.davils.kide.engine.core.data.dto.theme.ThemeFileRecord
import com.davils.kide.engine.core.fixture.Night
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.running
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.fault.ConfigFault
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.core.Application
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val NIGHT: String = "night"

private const val BAD: String = "bad"

private const val UNNAMED: String = "unnamed"

private const val APPEARANCE: String = "appearance.yaml"

private val PATIENCE: Duration = 20.seconds

private val Application.router: Router
    get() = checkNotNull(host.addons.find(Navigation)) { "The engine shows nothing" }

private fun File.theme(name: String): File {
    val folder = configFile("themes")
    folder.mkdirs()
    return folder.resolve("$name.yaml")
}

class ThemeFilesTest : FunSpec({
    context("the files of the themes") {
        test("are followed while Kide runs") {
            val root = tempdir()
            running(root) { application ->
                val themes = application.router.themes
                themes.put(id = NIGHT, scheme = Night) shouldBe true
                themes.find(NIGHT) shouldBe ThemeEntry(id = NIGHT, scheme = Night, origin = ThemeOrigin.User)
                root.theme(NIGHT).writeText("name: Night\nmode: light")
                eventually(PATIENCE) { themes.find(NIGHT)?.scheme shouldBe ColorScheme("Night", isDark = false) }
                themes.remove(NIGHT) shouldBe true
                root.theme(NIGHT).exists() shouldBe false
            }
        }

        test("that are broken are left out, told and never written over") {
            val root = tempdir()
            running(root) { _ -> }
            root.theme(BAD).writeText("colors:\n  accent: lavender")
            root.theme(UNNAMED).writeText("mode: light")
            running(root) { application ->
                val themes = application.router.themes
                themes.find(BAD) shouldBe null
                themes.find(UNNAMED)?.scheme shouldBe ColorScheme(UNNAMED, isDark = false)
                val configs = checkNotNull(application.host.addons.find(Config)) { "The engine keeps nothing" }
                configs.faults.value.map(ConfigFault::configuration) shouldBe listOf("themes/$BAD")
                themes.freeId("Bad") shouldBe "bad-2"
                themes.put(id = "bad-2", scheme = Night) shouldBe true
            }
            root.theme(BAD).readText() shouldContain "lavender"
        }

        test("of an administrator are there for everyone, and those of the user can be forbidden") {
            val shared = tempdir().enforcing(name = APPEARANCE, text = "darkTheme: $NIGHT\nownThemes: false")
            val folder = shared.resolve("policy").resolve("themes")
            folder.mkdir() shouldBe true
            folder.resolve("$NIGHT.yaml").writeText("name: Studio\nmode: dark")
            running(root = tempdir(), shared = shared) { application ->
                val themes = application.router.themes
                themes.find(NIGHT)?.origin shouldBe ThemeOrigin.Policy
                val appearance = application.router.appearance
                appearance.enforcement.value.isDarkThemeEnforced shouldBe true
                appearance.change { shown -> shown.copy(darkTheme = null) } shouldBe false
                themes.put(id = NIGHT, scheme = Night) shouldBe false
                themes.put(id = "mine", scheme = Night) shouldBe false
                themes.remove(NIGHT) shouldBe false
                themes.all.value.count(ThemeEntry::isOwn) shouldBe 0
            }
        }
    }

    context("the text of a theme") {
        test("leads to the same theme, with its roles and its terminal") {
            val scheme = Night.copy(
                roles = mapOf(ColorRole.entries.first() to Color(0xFF181825)),
                terminal = mapOf(TerminalColor.Cursor to Color(0xFFF5E0DC)),
            )
            ThemeFileRecord.of(scheme).toScheme(fallback = "other") shouldBe scheme
        }

        test("without a name is called like its file") {
            ThemeFileRecord(mode = ThemeFileRecord.Mode.Light).toScheme(fallback = "meadow") shouldBe
                ColorScheme(name = "meadow", isDark = false)
        }
    }
})
