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

package com.davils.kide.engine.core.data.service

import com.davils.kide.engine.core.data.repository.AppearanceRepository
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.appearance.ColorScheme
import com.davils.kide.engine.core.domain.model.appearance.FontSize
import com.davils.kide.engine.core.domain.model.appearance.InterfaceScale
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.running
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.core.Application
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.flow.first

private const val FILE: String = "appearance.yaml"

private fun Application.look(): AppearanceRepository {
    val addons = host.addons
    val router = addons.find(Navigation).shouldNotBeNull()
    return AppearanceRepository(AppearanceService(router.appearance))
}

class AppearanceServiceTest : FunSpec({
    context("the look of the engine") {
        test("starts with the defaults") {
            running(tempdir()) { application ->
                val display = application.look().display.current()
                display.scheme.value shouldBe ColorScheme.System
                display.fontSize.value shouldBe FontSize.Default
                display.interfaceScale.value shouldBe InterfaceScale.Default
            }
        }

        test("is kept for the next start") {
            val root = tempdir()
            running(root) { application ->
                val look = application.look()
                look.choose(FontSize(points = 18)) shouldBe true
                look.choose(InterfaceScale(percent = 125)) shouldBe true
                look.choose(ColorScheme.Dark) shouldBe true
            }
            running(root) { application ->
                val changes = application.look().display.changes
                val display = changes.first { found -> found.fontSize.value == FontSize(points = 18) }
                display.interfaceScale.value shouldBe InterfaceScale(percent = 125)
                display.scheme.value shouldBe ColorScheme.Dark
            }
        }

        test("keeps a theme for each appearance") {
            running(tempdir()) { application ->
                val addons = application.host.addons
                val router = addons.find(Navigation).shouldNotBeNull()
                val look = AppearanceService(router.appearance)
                look.writeTheme(isDark = true, id = "night") shouldBe true
                look.writeTheme(isDark = false, id = "day") shouldBe true
                val record = look.records.changes.first { found -> found.lightTheme == "day" }
                record.darkTheme shouldBe "night"
            }
        }

        test("writes the changed value alone") {
            val root = tempdir()
            running(root) { application -> application.look().choose(FontSize(points = 18)) shouldBe true }
            val text = root.configFile(FILE).readText()
            text shouldContain "textScale"
            text shouldNotContain "interfaceScale"
        }

        test("stays as an administrator enforces it") {
            val shared = tempdir().enforcing(name = FILE, text = "textScale: 2.0")
            running(root = tempdir(), shared = shared) { application ->
                val look = application.look()
                val display = look.display.current()
                display.fontSize.isEnforced shouldBe true
                display.interfaceScale.isEnforced shouldBe false
                look.choose(FontSize(points = 10)) shouldBe false
                look.display.current() shouldBe display
                display.fontSize.value shouldBe FontSize(points = 28)
            }
        }

        test("keeps the light colors an administrator enforces") {
            val shared = tempdir().enforcing(name = FILE, text = "mode: light")
            running(root = tempdir(), shared = shared) { application ->
                val look = application.look()
                look.display.current().scheme shouldBe Setting(value = ColorScheme.Light, isEnforced = true)
                look.choose(ColorScheme.Dark) shouldBe false
            }
        }
    }
})
