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
import com.davils.kide.sdk.core.fixture.HomeWindow
import com.davils.kide.sdk.core.fixture.Probe
import com.davils.kide.sdk.core.fixture.ProbePlugin
import com.davils.kide.sdk.core.fixture.ProbeRoute
import com.davils.kide.sdk.core.fixture.ProbeSettings
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.isActive

private val ID: AddonId = AddonId("com.davils.probe")

class PluginTest : FunSpec({
    context("a plugin") {
        test("starts with its state, its settings and its own page") {
            hosted(root = tempdir()) { navigation ->
                val pages = navigation.awaitWindow(HomeWindow).pages
                pages.navigate(ProbeRoute) shouldBe NavigationResult.NotFound
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val probe = navigation.host.addons.find(ID, Probe::class)
                probe.shouldNotBeNull()
                probe.settings.value.value shouldBe ProbeSettings()
                pages.navigate(ProbeRoute).isSuccess shouldBe true
                probe.scope.data.toString() shouldBe "data://plugins/com.davils.probe"
            }
        }

        test("takes everything back when it is unloaded and can come back") {
            hosted(root = tempdir()) { navigation ->
                val pages = navigation.awaitWindow(HomeWindow).pages
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val first = navigation.host.addons.find(ID, Probe::class)
                first.shouldNotBeNull()
                navigation.unload(ID)?.isClean shouldBe true
                first.isClosed shouldBe true
                first.scope.scope.isActive shouldBe false
                pages.navigate(ProbeRoute) shouldBe NavigationResult.NotFound
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val second = navigation.host.addons.find(ID, Probe::class)
                second?.isClosed shouldBe false
            }
        }

        test("reaches only what its manifest names") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val probe = navigation.host.addons.find(ID, Probe::class)
                probe.shouldNotBeNull()
                val refused = shouldThrow<IllegalStateException> { probe.scope.files }
                refused.message shouldContain "kide.files"
                val closed = shouldThrow<IllegalStateException> { probe.scope.projects }
                closed.message shouldContain "kide.projects"
            }
        }
    }
})
