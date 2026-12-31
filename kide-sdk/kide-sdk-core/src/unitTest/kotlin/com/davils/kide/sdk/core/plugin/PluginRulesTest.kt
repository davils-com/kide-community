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
import com.davils.kide.sdk.core.fixture.Home
import com.davils.kide.sdk.core.fixture.Probe
import com.davils.kide.sdk.core.fixture.ProbePlugin
import com.davils.kide.sdk.core.fixture.ProbeSettings
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kide.sdk.core.menubar.MenuBarSection
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.translation.core.message.Message
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.isActive

private val ID: AddonId = AddonId("com.davils.probe")
private val TITLE: Message = Message.of("Probe")
private val Definition: ConfigDefinition<ProbeSettings> = configuration(id = "com-davils-probe")

private val BROKEN: List<PluginBuilder<Unit>.() -> Unit> = listOf(
    {},
    { repeat(2) { start {} } },
    {
        start {}
        page(Home)
    },
    {
        start {}
        shortcut(shortcutAction(id = "kide.settings", title = "Settings")) {}
    },
    {
        start {}
        repeat(2) { settings(defaults = ProbeSettings(), title = TITLE) {} }
    },
    {
        start {}
        repeat(2) { tray {} }
    },
    {
        start {}
        repeat(2) { menuBar {} }
    },
    {
        start {}
        menuBar { repeat(2) { menu(id = "probe", title = TITLE) {} } }
    },
    {
        start {}
        menuBar { into(MenuBarSection.ViewTools) { entries({ flowOf(listOf(1)) }, limit = 21) { _ -> } } }
    },
    {
        start {}
        repeat(2) { inject(Slots.Home.Section) {} }
    },
    {
        start {}
        requires(id = "com.davils.absent", type = Probe::class)
    },
)

class PluginRulesTest : FunSpec({
    context("a plugin that breaks a rule") {
        test("is refused and leaves the others alone") {
            hosted(root = tempdir()) { navigation ->
                BROKEN.forEach { describe ->
                    val refused = navigation.load(BrokenPlugin(describe))
                    refused.failureOrNull().shouldNotBeNull()
                }
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
            }
        }
    }

    context("a plugin whose start fails") {
        test("is refused and ends its scope") {
            hosted(root = tempdir()) { navigation ->
                val scope = CompletableDeferred<PluginScope>()
                val broken = BrokenPlugin {
                    start {
                        val _ = scope.complete(this)
                        error("The plugin does not start")
                    }
                }
                val refused = navigation.load(broken)
                refused.failureOrNull().shouldNotBeNull()
                scope.await().scope.isActive shouldBe false
            }
        }
    }

    context("a plugin") {
        test("needs no stop and names every capability it uses") {
            hosted(root = tempdir()) { navigation ->
                val scope = CompletableDeferred<PluginScope>()
                val plain = BrokenPlugin {
                    val settings = settings(definition = Definition, defaults = ProbeSettings(), title = TITLE) {}
                    settings.toString() shouldBe "PluginSettings(com-davils-probe)"
                    start { val _ = scope.complete(this) }
                }
                navigation.load(plain).failureOrNull() shouldBe null
                val refused = shouldThrow<IllegalStateException> { scope.await().files }
                refused.message shouldContain "kide.files"
                navigation.unload(ID)?.isClean shouldBe true
            }
        }

        test("sees the log, the events, the windows and the other plugins of Kide") {
            hosted(root = tempdir()) { navigation ->
                navigation.load(ProbePlugin()).failureOrNull() shouldBe null
                val probe = navigation.host.addons.find(ID, Probe::class)
                val scope = probe?.scope
                scope.shouldNotBeNull()
                scope.events shouldBe navigation.host.events
                scope.windows shouldBe navigation.router.windows
                scope.plugins.running.contains(ID) shouldBe true
                scope.log.shouldNotBeNull()
                scope.manifest.name shouldBe "Probe"
            }
        }
    }
})
