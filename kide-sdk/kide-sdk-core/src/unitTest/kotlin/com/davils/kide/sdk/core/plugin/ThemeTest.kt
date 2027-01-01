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

package com.davils.kide.sdk.core.plugin

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.fixture.BrokenPlugin
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.ui.core.scheme.ColorScheme
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

private const val MEADOW: String = "night-meadow"

private const val OWNED: String = "com.davils.probe.$MEADOW"

private val LONGEST = 5.seconds

private val Scheme: ColorScheme = ColorScheme(name = "Night meadow", isDark = true)

class ThemeTest : FunSpec({
    context("a theme of a plugin") {
        test("can be chosen while the plugin runs") {
            hosted(root = tempdir()) { navigation ->
                val themes = navigation.router.themes
                val plugin = BrokenPlugin {
                    start {}
                    theme(id = MEADOW, scheme = Scheme)
                }
                navigation.load(plugin).isSuccess shouldBe true
                val theme = themes.find(OWNED).shouldNotBeNull()
                theme.scheme shouldBe Scheme
                theme.origin shouldBe ThemeOrigin.Application
                navigation.unload(AddonId("com.davils.probe"))?.isClean shouldBe true
                eventually(LONGEST) { themes.find(OWNED).shouldBeNull() }
            }
        }

        test("has an id in lower case that no other one of the plugin has") {
            hosted(root = tempdir()) { navigation ->
                val shouting = BrokenPlugin {
                    start {}
                    theme(id = "Meadow", scheme = Scheme)
                }
                navigation.load(shouting).isSuccess shouldBe false
                val twice = BrokenPlugin {
                    start {}
                    repeat(2) { theme(id = MEADOW, scheme = Scheme) }
                }
                navigation.load(twice).isSuccess shouldBe false
                val themes = navigation.router.themes
                themes.find(OWNED).shouldBeNull()
            }
        }
    }
})
