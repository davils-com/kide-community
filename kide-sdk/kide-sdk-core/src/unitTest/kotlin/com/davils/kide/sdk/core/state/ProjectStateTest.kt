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

package com.davils.kide.sdk.core.state

import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.fixture.ProbeSettings
import com.davils.kide.sdk.core.fixture.SharedStatesAddon
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.service.SHELF
import com.davils.kide.sdk.core.fixture.service.shelf
import com.davils.kide.sdk.core.fixture.service.shelfPlugin
import com.davils.kide.sdk.core.project.Project
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private val Remembered: ConfigDefinition<ProbeSettings> = configuration(id = "remembered")

private val PROJECT = Project(name = "Shop", root = Path.parse("project-1://"))

class ProjectStateTest : FunSpec({
    test("a plugin reads and changes what it remembers under its own id") {
        hosted(root = tempdir()) { navigation ->
            val states = mutableListOf<ProjectState<ProbeSettings>>()
            navigation.shelf("kide.projects") { states += state(Remembered) }
            val remembered = states.single()
            remembered.read(PROJECT) shouldBe null
            remembered.update(PROJECT) { value -> value } shouldBe true
            val addons = navigation.host.addons
            val shared = addons.find(SharedStatesAddon).shouldNotBeNull()
            shared.asked shouldBe listOf("read $SHELF remembered Shop", "update $SHELF remembered Shop")
            "$remembered" shouldBe "ProjectState(remembered)"
        }
    }

    test("a plugin remembers a definition once") {
        hosted(root = tempdir()) { navigation ->
            val plugin = shelfPlugin("kide.projects") { repeat(2) { val _ = state(Remembered) } }
            val loaded = navigation.host.load(plugin)
            loaded.failureOrNull().shouldNotBeNull()
        }
    }

    test("a plugin without the projects remembers nothing for them") {
        hosted(root = tempdir()) { navigation ->
            val plugin = shelfPlugin { val _ = state(Remembered) }
            val loaded = navigation.host.load(plugin)
            loaded.failureOrNull().shouldNotBeNull()
        }
    }

    test("a definition is told with its plugin") {
        val id = AddonId("com.davils.probe")
        "${StateDefinition(plugin = id, definition = Remembered)}" shouldBe
            "StateDefinition(plugin=$id, definition=remembered)"
    }
})
