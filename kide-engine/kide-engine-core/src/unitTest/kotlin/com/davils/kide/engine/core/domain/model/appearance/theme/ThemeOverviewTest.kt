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

package com.davils.kide.engine.core.domain.model.appearance.theme

import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.fixture.Night
import com.davils.kiro.ui.core.scheme.ColorScheme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val light: Theme =
    Theme(id = "kiro-light", scheme = ColorScheme(name = "Light", isDark = false), owner = ThemeOwner.Kide)

private val dark: Theme =
    Theme(id = "kiro-dark", scheme = ColorScheme(name = "Dark", isDark = true), owner = ThemeOwner.Kide)

private val night: Theme = Theme(id = "night", scheme = Night, owner = ThemeOwner.User)

private val themes: List<Theme> = listOf(light, dark, night)

class ThemeOverviewTest : FunSpec({
    context("the themes and the choice among them") {
        test("show the one of Kide until another one is chosen") {
            val overview = ThemeOverview(themes)
            overview.shown(isDark = false) shouldBe light
            overview.shown(isDark = true) shouldBe dark
            overview.isShown(night) shouldBe false
            overview.copy(dark = Setting(night.id)).shown(isDark = true) shouldBe night
        }

        test("offer a theme for the appearance it is made for alone") {
            val overview = ThemeOverview(themes = themes, light = Setting(night.id))
            overview.of(isDark = true) shouldBe listOf(dark, night)
            overview.shown(isDark = false) shouldBe light
            overview.missing shouldBe listOf(night.id)
        }

        test("name what is chosen and not there") {
            val overview = ThemeOverview(themes = themes, light = Setting("gone"), dark = Setting(night.id))
            overview.missing shouldBe listOf("gone")
            ThemeOverview(themes).missing shouldBe emptyList()
        }
    }
})
