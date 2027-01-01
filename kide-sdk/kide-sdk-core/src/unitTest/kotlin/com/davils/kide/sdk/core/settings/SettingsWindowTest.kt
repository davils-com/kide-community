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

package com.davils.kide.sdk.core.settings

import com.davils.kide.sdk.core.fixture.HomeRoute
import com.davils.kide.sdk.core.fixture.SettingsMockAddon
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.service.shelf
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class SettingsWindowTest : FunSpec({
    context("the way of a plugin to the settings") {
        test("opens them on the page it names, and says so when there are none") {
            hosted(root = tempdir()) { navigation ->
                val plugin = navigation.shelf { }.plugin
                plugin.openSettings(HomeRoute) shouldBe false
                val loaded = navigation.host.load(SettingsMockAddon)
                loaded.getOrNull() shouldNotBe null
                plugin.openSettings(HomeRoute) shouldBe true
                val addons = navigation.host.addons
                val settings = addons.find(SettingsMockAddon)
                settings?.opened shouldBe listOf(HomeRoute)
            }
        }
    }
})
